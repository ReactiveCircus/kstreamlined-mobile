package io.github.reactivecircus.chameleon.compiler.ir

import org.jetbrains.kotlin.backend.common.IrElementTransformerVoidWithContext
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.descriptors.DescriptorVisibilities
import org.jetbrains.kotlin.descriptors.Modality
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.UNDEFINED_OFFSET
import org.jetbrains.kotlin.ir.builders.declarations.addValueParameter
import org.jetbrains.kotlin.ir.builders.declarations.buildFun
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irCall
import org.jetbrains.kotlin.ir.builders.irGet
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrEnumEntry
import org.jetbrains.kotlin.ir.declarations.IrParameterKind
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.IrValueParameter
import org.jetbrains.kotlin.ir.expressions.IrAnnotation
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.impl.IrConstImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrGetEnumValueImpl
import org.jetbrains.kotlin.ir.expressions.impl.IrGetValueImpl
import org.jetbrains.kotlin.ir.types.defaultType
import org.jetbrains.kotlin.ir.types.getClass
import org.jetbrains.kotlin.ir.util.callableId
import org.jetbrains.kotlin.ir.util.classId
import org.jetbrains.kotlin.ir.util.copyTo
import org.jetbrains.kotlin.ir.util.deepCopyWithSymbols
import org.jetbrains.kotlin.ir.util.functions
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.util.isEnumClass
import org.jetbrains.kotlin.ir.util.patchDeclarationParents
import org.jetbrains.kotlin.ir.visitors.IrVisitorVoid
import org.jetbrains.kotlin.ir.visitors.acceptChildrenVoid
import org.jetbrains.kotlin.name.Name

internal class ChameleonClassTransformer(
    private val pluginContext: IrPluginContext,
    private val chameleonSymbols: ChameleonSymbols,
) : IrElementTransformerVoidWithContext() {
    override fun visitClassNew(declaration: IrClass): IrStatement {
        if (!declaration.hasAnnotation(chameleonSymbols.chameleonAnnotation)) {
            return super.visitClassNew(declaration)
        }

        val candidateFunctions = declaration.functions.filter { fn ->
            fn.overriddenSymbols.isEmpty() &&
                chameleonSymbols.testAnnotations.any { fn.hasAnnotation(it) }
        }.toList()

        for (function in candidateFunctions) {
            transformTestFunction(declaration, function)
        }

        return super.visitClassNew(declaration)
    }

    private fun transformTestFunction(parentClass: IrClass, function: IrSimpleFunction) {
        val regularParams = function.parameters.filter { it.kind == IrParameterKind.Regular }
        val paramDimensions = mutableListOf<ParameterDimension>()
        for (param in regularParams) {
            val dimension = createParameterDimension(param) ?: return
            paramDimensions += dimension
        }

        val needsThemeVariant = hasUnconfiguredSnapshotCall(function)
        if (!needsThemeVariant && paramDimensions.isEmpty()) return

        val originalAnnotations = function.annotations.toList()
        function.annotations = emptyList()
        function.visibility = DescriptorVisibilities.PRIVATE

        val allDimensions = mutableListOf<ParameterDimension>()
        if (needsThemeVariant) {
            val themeParamName = if (regularParams.none { it.name.asString() == "themeVariant" }) {
                "themeVariant"
            } else {
                "\$themeVariant"
            }
            val injectedThemeParam = function.addValueParameter {
                name = Name.identifier(themeParamName)
                type = chameleonSymbols.themeVariantEnum.defaultType
            }
            function.body?.transform(SnapshotCallTransformer(injectedThemeParam), null)
            allDimensions += ParameterDimension(
                targetParam = injectedThemeParam,
                options = chameleonSymbols.themeVariantEntries.map { entry ->
                    ArgumentOption(
                        suffixSegment = entry.name.asString(),
                        createArg = {
                            IrGetEnumValueImpl(
                                startOffset = UNDEFINED_OFFSET,
                                endOffset = UNDEFINED_OFFSET,
                                type = injectedThemeParam.type,
                                symbol = entry.symbol,
                            )
                        },
                    )
                },
            )
        }
        allDimensions += paramDimensions

        val combinations = cartesianProduct(allDimensions)
        val insertionIndex = declarationInsertionIndex(parentClass, function)
        val wrappers = combinations.map { combination ->
            createWrapperFunction(
                parentClass = parentClass,
                targetFunction = function,
                originalAnnotations = originalAnnotations,
                combination = combination,
            )
        }
        parentClass.declarations.addAll(insertionIndex, wrappers)
        for (wrapper in wrappers) {
            pluginContext.metadataDeclarationRegistrar.registerFunctionAsMetadataVisible(wrapper)
        }
    }

    private fun createParameterDimension(param: IrValueParameter): ParameterDimension? {
        val paramName = param.name.asString()
        if (param.type == pluginContext.irBuiltIns.booleanType) {
            return ParameterDimension(
                targetParam = param,
                options = listOf(false, true).map { value ->
                    ArgumentOption(
                        suffixSegment = "$paramName=$value",
                        createArg = {
                            IrConstImpl.boolean(
                                startOffset = UNDEFINED_OFFSET,
                                endOffset = UNDEFINED_OFFSET,
                                type = pluginContext.irBuiltIns.booleanType,
                                value = value,
                            )
                        },
                    )
                },
            )
        }
        val paramClass = param.type.getClass()
        if (paramClass != null && paramClass.isEnumClass) {
            val entries = paramClass.declarations.filterIsInstance<IrEnumEntry>()
            if (entries.isEmpty()) return null
            return ParameterDimension(
                targetParam = param,
                options = entries.map { entry ->
                    ArgumentOption(
                        suffixSegment = "$paramName=${entry.name.asString()}",
                        createArg = {
                            IrGetEnumValueImpl(
                                startOffset = UNDEFINED_OFFSET,
                                endOffset = UNDEFINED_OFFSET,
                                type = param.type,
                                symbol = entry.symbol,
                            )
                        },
                    )
                },
            )
        }
        return null
    }

    private fun hasUnconfiguredSnapshotCall(function: IrSimpleFunction): Boolean {
        val body = function.body ?: return false
        var found = false
        val snapshotCallableId = chameleonSymbols.snapshotFunction.owner.callableId
        val themeVariantEnumClassId = chameleonSymbols.themeVariantEnum.owner.classId
        body.acceptChildrenVoid(
            object : IrVisitorVoid() {
                override fun visitElement(element: IrElement) {
                    if (found) return
                    element.acceptChildrenVoid(this)
                }

                override fun visitCall(expression: IrCall) {
                    if (found) return
                    if (expression.symbol.owner.callableId == snapshotCallableId) {
                        val themeParam = expression.symbol.owner.parameters.first {
                            it.type.getClass()?.classId == themeVariantEnumClassId
                        }
                        if (expression.arguments[themeParam.indexInParameters] == null) {
                            found = true
                            return
                        }
                    }
                    super.visitCall(expression)
                }
            },
        )
        return found
    }

    private fun createWrapperFunction(
        parentClass: IrClass,
        targetFunction: IrSimpleFunction,
        originalAnnotations: List<IrAnnotation>,
        combination: List<Pair<IrValueParameter, ArgumentOption>>,
    ): IrSimpleFunction {
        val suffix = combination.joinToString(separator = ",", prefix = "{", postfix = "}") { it.second.suffixSegment }
        val wrapperName = "${targetFunction.name.asString()}$suffix"
        val wrapper = pluginContext.irFactory.buildFun {
            startOffset = targetFunction.startOffset
            endOffset = targetFunction.endOffset
            origin = IrDeclarationOrigin.DEFINED
            name = Name.identifier(wrapperName)
            visibility = DescriptorVisibilities.PUBLIC
            modality = Modality.FINAL
            returnType = targetFunction.returnType
        }
        wrapper.parent = parentClass
        wrapper.parameters = listOf(parentClass.thisReceiver!!.copyTo(wrapper))
        wrapper.annotations = originalAnnotations.map { it.deepCopyWithSymbols(wrapper) }
        wrapper.body = DeclarationIrBuilder(pluginContext, wrapper.symbol).irBlockBody {
            val call = irCall(targetFunction.symbol).apply {
                arguments[0] = irGet(wrapper.dispatchReceiverParameter!!)
                for ([targetParam, option] in combination) {
                    arguments[targetParam.indexInParameters] = option.createArg()
                }
            }
            if (targetFunction.returnType == pluginContext.irBuiltIns.unitType) {
                +call
            } else {
                +irReturn(call)
            }
        }
        wrapper.patchDeclarationParents(parentClass)
        return wrapper
    }

    private fun declarationInsertionIndex(parentClass: IrClass, function: IrSimpleFunction): Int {
        val index = parentClass.declarations.indexOf(function)
        return if (index >= 0) index + 1 else parentClass.declarations.size
    }

    private inner class SnapshotCallTransformer(
        private val injectedThemeParam: IrValueParameter,
    ) : IrElementTransformerVoidWithContext() {
        private val snapshotCallableId = chameleonSymbols.snapshotFunction.owner.callableId
        private val themeVariantEnumClassId = chameleonSymbols.themeVariantEnum.owner.classId

        override fun visitCall(expression: IrCall): IrExpression {
            if (expression.symbol.owner.callableId == snapshotCallableId) {
                val snapshotThemeParam = expression.symbol.owner.parameters.first {
                    it.type.getClass()?.classId == themeVariantEnumClassId
                }
                if (expression.arguments[snapshotThemeParam.indexInParameters] == null) {
                    expression.arguments[snapshotThemeParam.indexInParameters] = IrGetValueImpl(
                        startOffset = expression.startOffset,
                        endOffset = expression.endOffset,
                        type = injectedThemeParam.type,
                        symbol = injectedThemeParam.symbol,
                    )
                }
            }
            return super.visitCall(expression)
        }
    }

    private class ArgumentOption(
        val suffixSegment: String,
        val createArg: () -> IrExpression,
    )

    private class ParameterDimension(
        val targetParam: IrValueParameter,
        val options: List<ArgumentOption>,
    )

    private fun cartesianProduct(
        dimensions: List<ParameterDimension>,
    ): List<List<Pair<IrValueParameter, ArgumentOption>>> {
        var acc = listOf<List<Pair<IrValueParameter, ArgumentOption>>>(emptyList())
        for (dimension in dimensions) {
            acc = acc.flatMap { prefix ->
                dimension.options.map { option ->
                    prefix + (dimension.targetParam to option)
                }
            }
        }
        return acc
    }
}
