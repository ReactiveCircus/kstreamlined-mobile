// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon

@Chameleon
class ComponentTest {
    @org.junit.Test
    suspend fun <!SUSPEND_TEST_FUNCTION_NOT_ALLOWED!>junitSuspend<!>() {}

    @kotlin.test.Test
    <!UNSUPPORTED_SUSPEND_TEST!>suspend<!> fun <!SUSPEND_TEST_FUNCTION_NOT_ALLOWED!>kotlinTestSuspend<!>() {}

    @org.junit.Test
    fun <T> <!GENERIC_TEST_FUNCTION_NOT_ALLOWED!>junitGeneric<!>() {}

    @kotlin.test.Test
    fun <T> <!GENERIC_TEST_FUNCTION_NOT_ALLOWED!>kotlinTestGeneric<!>() {}

    private suspend fun <T> helper(value: T): T = value
}
