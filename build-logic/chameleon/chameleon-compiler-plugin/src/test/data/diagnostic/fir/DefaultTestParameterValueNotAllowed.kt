// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon

@Chameleon
class ComponentTest {
    @org.junit.Test
    fun snapshot_Component(
        saved: Boolean = <!DEFAULT_TEST_PARAMETER_VALUE_NOT_ALLOWED!>false<!>,
        variant: ThemeVariant = <!DEFAULT_TEST_PARAMETER_VALUE_NOT_ALLOWED!>ThemeVariant.Light<!>,
    ) {}
}
