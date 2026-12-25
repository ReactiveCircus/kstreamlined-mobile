package io.github.reactivecircus.chameleon.compiler.fir

import io.github.reactivecircus.chameleon.compiler.ClassIds
import org.jetbrains.kotlin.descriptors.ClassKind
import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirNamedFunctionChecker
import org.jetbrains.kotlin.fir.declarations.FirNamedFunction
import org.jetbrains.kotlin.fir.declarations.hasAnnotation
import org.jetbrains.kotlin.fir.declarations.toAnnotationClassId
import org.jetbrains.kotlin.fir.declarations.utils.isSuspend
import org.jetbrains.kotlin.fir.declarations.utils.nameOrSpecialName
import org.jetbrains.kotlin.fir.resolve.getContainingClass
import org.jetbrains.kotlin.fir.types.abbreviatedType
import org.jetbrains.kotlin.fir.types.canBeNull
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.fir.types.isBoolean
import org.jetbrains.kotlin.fir.types.renderReadable
import org.jetbrains.kotlin.fir.types.toRegularClassSymbol

internal object ChameleonTestFunctionChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirNamedFunction) {
        if (declaration.annotations.isEmpty()) return
        val session = context.session
        if (!declaration.hasTestAnnotation(session)) return
        val containingClass = declaration.getContainingClass() ?: return
        if (!containingClass.hasAnnotation(ClassIds.Chameleon.Annotation, session)) return

        val functionName = declaration.nameOrSpecialName.asString()

        if (declaration.isSuspend) {
            reporter.reportOn(
                declaration.source,
                ChameleonDiagnostics.SUSPEND_TEST_FUNCTION_NOT_ALLOWED,
                functionName,
            )
        }

        if (declaration.typeParameters.isNotEmpty()) {
            reporter.reportOn(
                declaration.source,
                ChameleonDiagnostics.GENERIC_TEST_FUNCTION_NOT_ALLOWED,
                functionName,
            )
        }

        for (param in declaration.valueParameters) {
            val paramName = param.name.asString()
            val coneType = param.returnTypeRef.coneType
            val isSupportedType = !param.isVararg &&
                !coneType.canBeNull(session) &&
                (
                    coneType.isBoolean ||
                        param.returnTypeRef.toRegularClassSymbol(session)?.classKind == ClassKind.ENUM_CLASS
                    )
            if (!isSupportedType) {
                reporter.reportOn(
                    param.source,
                    ChameleonDiagnostics.UNSUPPORTED_TEST_PARAMETER_TYPE,
                    paramName,
                    functionName,
                    coneType.renderReadable(),
                )
            }
            if (param.defaultValue != null) {
                reporter.reportOn(
                    param.defaultValue?.source ?: param.source,
                    ChameleonDiagnostics.DEFAULT_TEST_PARAMETER_VALUE_NOT_ALLOWED,
                    paramName,
                    functionName,
                )
            }
        }
    }
}

private val TestAnnotationClassIds = setOf(ClassIds.JUnit.Test, ClassIds.KotlinTest.Test)

private fun FirNamedFunction.hasTestAnnotation(session: FirSession): Boolean =
    annotations.any { annotation ->
        annotation.toAnnotationClassId(session) in TestAnnotationClassIds ||
            annotation.annotationTypeRef.coneType.abbreviatedType?.classId in TestAnnotationClassIds
    }
