package io.github.reactivecircus.routebinding.compiler.ir

import io.github.reactivecircus.routebinding.compiler.ClassIds
import io.github.reactivecircus.routebinding.compiler.fir.RouteBindingTargetData
import io.github.reactivecircus.routebinding.compiler.fir.routeBindingTargetData
import io.github.reactivecircus.routebinding.compiler.ir.symbols.Nav3Symbols
import org.jetbrains.kotlin.backend.common.IrElementTransformerVoidWithContext
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.descriptors.DescriptorVisibilities
import org.jetbrains.kotlin.fir.backend.FirMetadataSource
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.UNDEFINED_OFFSET
import org.jetbrains.kotlin.ir.builders.IrBlockBodyBuilder
import org.jetbrains.kotlin.ir.builders.declarations.addValueParameter
import org.jetbrains.kotlin.ir.builders.declarations.buildFun
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irCall
import org.jetbrains.kotlin.ir.builders.irCallWithSubstitutedType
import org.jetbrains.kotlin.ir.builders.irDelegatingConstructorCall
import org.jetbrains.kotlin.ir.builders.irGet
import org.jetbrains.kotlin.ir.builders.irGetObject
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrFunction
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.IrStatementOrigin
import org.jetbrains.kotlin.ir.expressions.impl.IrFunctionExpressionImpl
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.IrTypeSubstitutor
import org.jetbrains.kotlin.ir.types.defaultType
import org.jetbrains.kotlin.ir.types.getClass
import org.jetbrains.kotlin.ir.types.impl.makeTypeProjection
import org.jetbrains.kotlin.ir.util.classId
import org.jetbrains.kotlin.ir.util.classIdOrFail
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.file
import org.jetbrains.kotlin.ir.util.functions
import org.jetbrains.kotlin.ir.util.hasDefaultValue
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.SpecialNames
import org.jetbrains.kotlin.types.Variance

internal class RouteBindingClassTransformer(
    private val pluginContext: IrPluginContext,
    private val nav3Symbols: Nav3Symbols,
) : IrElementTransformerVoidWithContext() {
    override fun visitClassNew(declaration: IrClass): IrStatement {
        if (declaration.origin == RouteBindingOrigins.NavEntryInstallerClassDeclaration) {
            val targetData = declaration.routeBindingTargetData
                ?: error("Missing RouteBindingTargetData on ${declaration.classIdOrFail}")
            transformNavEntryInstallerClass(irClass = declaration, targetData = targetData)
        }
        return super.visitClassNew(declaration)
    }

    private fun transformNavEntryInstallerClass(irClass: IrClass, targetData: RouteBindingTargetData) {
        val sourceFunctionSymbol = targetData.sourceFunctionSymbol
        val sourceFunction = pluginContext.finderForSource(irClass.file)
            .findFunctions(sourceFunctionSymbol.callableId)
            .firstOrNull {
                (it.owner.metadata as? FirMetadataSource.Function)?.fir?.symbol == sourceFunctionSymbol
            }
            ?.owner
            ?: error("Could not find IR function for ${sourceFunctionSymbol.callableId}")

        irClass.constructors.forEach { constructor ->
            constructor.body = DeclarationIrBuilder(pluginContext, constructor.symbol).irBlockBody {
                +irDelegatingConstructorCall(pluginContext.irBuiltIns.anyClass.owner.constructors.single())
            }
        }

        val installFunction = irClass.functions.first {
            it.origin == RouteBindingOrigins.InstallFunction
        }

        installFunction.body = DeclarationIrBuilder(pluginContext, installFunction.symbol).irBlockBody {
            createInstallFunctionBody(
                sourceFunction = sourceFunction,
                targetData = targetData,
                installFunction = installFunction,
            )
        }
    }

    private fun IrBlockBodyBuilder.createInstallFunctionBody(
        sourceFunction: IrSimpleFunction,
        targetData: RouteBindingTargetData,
        installFunction: IrFunction,
    ) {
        val finder = pluginContext.finderForSource(sourceFunction.file)
        val routeClassId = targetData.resolveRouteClassId()
            ?: error("Missing route argument on @RouteBinding for ${sourceFunction.name}")
        val routeType = finder.findClass(routeClassId)?.defaultType
            ?: error("Could not find route class <$routeClassId> for ${sourceFunction.name}")
        val entryFunction = nav3Symbols.entryFunction

        val metadataProviderClass = targetData.resolveMetadataProviderClassId()?.let { metadataProviderClassId ->
            finder.findClass(metadataProviderClassId)?.owner
                ?: error("Could not find metadataProvider class <$metadataProviderClassId> for ${sourceFunction.name}")
        }
        val hasMetadataProvider = metadataProviderClass != null

        +irCallWithSubstitutedType(entryFunction, listOf(routeType)).apply {
            val entryProviderScopeParam = installFunction.parameters.first {
                it.type.getClass()?.classId == ClassIds.Nav3.EntryProviderScope
            }
            dispatchReceiver = irGet(entryProviderScopeParam)

            val entryFunctionParams = entryFunction.owner.parameters

            if (hasMetadataProvider) {
                val provideFunction = metadataProviderClass.functions.first {
                    it.name == Name.identifier("provide")
                }
                val metadataParamIndex = entryFunctionParams.indexOfFirst {
                    it.name == Name.identifier("metadata")
                }
                arguments[metadataParamIndex] = irCall(provideFunction).apply {
                    dispatchReceiver = irGetObject(metadataProviderClass.symbol)
                }
            }

            val contentParamType = entryFunctionParams.last().type
            val lambdaFunctionType = IrTypeSubstitutor(
                typeParameters = entryFunction.owner.typeParameters.map { it.symbol },
                typeArguments = listOf(makeTypeProjection(routeType, Variance.INVARIANT)),
            ).substitute(contentParamType)

            val lambdaExpression = pluginContext.createLambdaIrFunctionExpression(
                lambdaFunctionType = lambdaFunctionType,
            ) {
                parent = installFunction
                val itParam = addValueParameter(name = "it", type = routeType)
                body = DeclarationIrBuilder(pluginContext, symbol).irBlockBody {
                    +irCall(sourceFunction.symbol).apply {
                        sourceFunction.parameters.forEachIndexed { index, parameter ->
                            if (parameter.hasDefaultValue()) return@forEachIndexed
                            if (parameter.type == routeType) {
                                arguments[index] = irGet(itParam)
                            } else {
                                arguments[index] = irGet(
                                    installFunction.parameters.single { it.type == parameter.type },
                                )
                            }
                        }
                    }
                }
            }
            arguments[entryFunctionParams.size - 1] = lambdaExpression
        }
    }

    private fun IrPluginContext.createLambdaIrFunctionExpression(
        lambdaFunctionType: IrType,
        block: IrSimpleFunction.() -> Unit = {},
    ): IrExpression {
        val lambda = irFactory.buildFun {
            name = SpecialNames.ANONYMOUS
            origin = IrDeclarationOrigin.LOCAL_FUNCTION_FOR_LAMBDA
            visibility = DescriptorVisibilities.LOCAL
            returnType = irBuiltIns.unitType
        }.apply(block)

        return IrFunctionExpressionImpl(
            startOffset = UNDEFINED_OFFSET,
            endOffset = UNDEFINED_OFFSET,
            type = lambdaFunctionType,
            function = lambda,
            origin = IrStatementOrigin.LAMBDA,
        )
    }
}
