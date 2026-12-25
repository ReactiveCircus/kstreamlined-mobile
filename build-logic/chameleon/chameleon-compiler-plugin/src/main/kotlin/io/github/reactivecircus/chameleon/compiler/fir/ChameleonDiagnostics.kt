@file:Suppress("PropertyName")

package io.github.reactivecircus.chameleon.compiler.fir

import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactoryToRendererMap
import org.jetbrains.kotlin.diagnostics.KtDiagnosticsContainer
import org.jetbrains.kotlin.diagnostics.SourceElementPositioningStrategies.DEFAULT
import org.jetbrains.kotlin.diagnostics.SourceElementPositioningStrategies.NAME_IDENTIFIER
import org.jetbrains.kotlin.diagnostics.error1
import org.jetbrains.kotlin.diagnostics.error2
import org.jetbrains.kotlin.diagnostics.error3
import org.jetbrains.kotlin.diagnostics.rendering.BaseDiagnosticRendererFactory
import org.jetbrains.kotlin.diagnostics.rendering.CommonRenderers
import org.jetbrains.kotlin.psi.KtElement

internal object ChameleonDiagnostics : KtDiagnosticsContainer() {
    val INVALID_CHAMELEON_CLASS_TARGET by error1<KtElement, String>(NAME_IDENTIFIER)
    val CHAMELEON_CLASS_CONSTRUCTOR_PARAMETERS_NOT_ALLOWED by error1<KtElement, String>(DEFAULT)
    val SUSPEND_TEST_FUNCTION_NOT_ALLOWED by error1<KtElement, String>(NAME_IDENTIFIER)
    val GENERIC_TEST_FUNCTION_NOT_ALLOWED by error1<KtElement, String>(NAME_IDENTIFIER)
    val UNSUPPORTED_TEST_PARAMETER_TYPE by error3<KtElement, String, String, String>(DEFAULT)
    val DEFAULT_TEST_PARAMETER_VALUE_NOT_ALLOWED by error2<KtElement, String, String>(DEFAULT)

    override fun getRendererFactory(): BaseDiagnosticRendererFactory {
        return ChameleonErrors
    }
}

private object ChameleonErrors : BaseDiagnosticRendererFactory() {
    override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("Chameleon") {
        it.put(
            ChameleonDiagnostics.INVALID_CHAMELEON_CLASS_TARGET,
            "`@Chameleon` class `{0}` must be a concrete, non-inner class.",
            CommonRenderers.STRING,
        )
        it.put(
            ChameleonDiagnostics.CHAMELEON_CLASS_CONSTRUCTOR_PARAMETERS_NOT_ALLOWED,
            "`@Chameleon` class `{0}` must not have primary constructor parameters.",
            CommonRenderers.STRING,
        )
        it.put(
            ChameleonDiagnostics.SUSPEND_TEST_FUNCTION_NOT_ALLOWED,
            "`@Test` function `{0}` in `@Chameleon` class cannot be `suspend`.",
            CommonRenderers.STRING,
        )
        it.put(
            ChameleonDiagnostics.GENERIC_TEST_FUNCTION_NOT_ALLOWED,
            "`@Test` function `{0}` in `@Chameleon` class cannot declare type parameters.",
            CommonRenderers.STRING,
        )
        it.put(
            ChameleonDiagnostics.UNSUPPORTED_TEST_PARAMETER_TYPE,
            "Parameter `{0}` of `@Test` function `{1}` in `@Chameleon` class has unsupported type `{2}`. " +
                "Only non-nullable `Boolean` and `Enum` types are supported.",
            CommonRenderers.STRING,
            CommonRenderers.STRING,
            CommonRenderers.STRING,
        )
        it.put(
            ChameleonDiagnostics.DEFAULT_TEST_PARAMETER_VALUE_NOT_ALLOWED,
            "Parameter `{0}` of `@Test` function `{1}` in `@Chameleon` class cannot have a default value.",
            CommonRenderers.STRING,
            CommonRenderers.STRING,
        )
    }
}
