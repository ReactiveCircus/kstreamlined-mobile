package io.github.reactivecircus.chameleon.compiler.fir

import io.github.reactivecircus.chameleon.compiler.ClassIds
import org.jetbrains.kotlin.descriptors.ClassKind
import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirClassChecker
import org.jetbrains.kotlin.fir.declarations.FirClass
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.hasAnnotation
import org.jetbrains.kotlin.fir.declarations.primaryConstructorIfAny
import org.jetbrains.kotlin.fir.declarations.utils.isAbstract
import org.jetbrains.kotlin.fir.declarations.utils.isInner
import org.jetbrains.kotlin.fir.declarations.utils.isSealed
import org.jetbrains.kotlin.fir.declarations.utils.nameOrSpecialName

internal object ChameleonClassChecker : FirClassChecker(MppCheckerKind.Common) {
    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirClass) {
        if (!declaration.hasAnnotation(ClassIds.Chameleon.Annotation, context.session)) return

        val className = declaration.nameOrSpecialName.asString()
        val isValidClass = declaration is FirRegularClass &&
            declaration.classKind == ClassKind.CLASS &&
            !declaration.isAbstract &&
            !declaration.isSealed &&
            !declaration.isInner
        if (!isValidClass) {
            reporter.reportOn(
                declaration.source,
                ChameleonDiagnostics.INVALID_CHAMELEON_CLASS_TARGET,
                className,
            )
            return
        }

        val primaryConstructor = declaration.primaryConstructorIfAny(context.session)
        if (primaryConstructor != null && primaryConstructor.valueParameterSymbols.isNotEmpty()) {
            reporter.reportOn(
                primaryConstructor.source ?: declaration.source,
                ChameleonDiagnostics.CHAMELEON_CLASS_CONSTRUCTOR_PARAMETERS_NOT_ALLOWED,
                className,
            )
        }
    }
}
