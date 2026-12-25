// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon

@Chameleon
class ComponentTest {
    @org.junit.Test
    fun junitUnsupported(
        <!UNSUPPORTED_TEST_PARAMETER_TYPE!>text: String<!>,
        <!UNSUPPORTED_TEST_PARAMETER_TYPE!>count: Int<!>,
        <!UNSUPPORTED_TEST_PARAMETER_TYPE!>nullableBool: Boolean?<!>,
        <!UNSUPPORTED_TEST_PARAMETER_TYPE!>nullableEnum: ThemeVariant?<!>,
        <!UNSUPPORTED_TEST_PARAMETER_TYPE!>vararg flags: Boolean<!>,
    ) {}

    @kotlin.test.Test
    fun kotlinTestUnsupported(
        <!UNSUPPORTED_TEST_PARAMETER_TYPE!>text: String<!>,
    ) {}

    @org.junit.Test
    fun valid(flag: Boolean, variant: ThemeVariant) {}

    private fun render(label: String, count: Int = 0) {}
}
