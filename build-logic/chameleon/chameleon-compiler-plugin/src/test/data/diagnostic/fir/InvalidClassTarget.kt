// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon

@Chameleon
abstract class <!INVALID_CHAMELEON_CLASS_TARGET!>AbstractTest<!>

@Chameleon
sealed class <!INVALID_CHAMELEON_CLASS_TARGET!>SealedTest<!>

@Chameleon
interface <!INVALID_CHAMELEON_CLASS_TARGET!>InterfaceTest<!>

@Chameleon
object <!INVALID_CHAMELEON_CLASS_TARGET!>ObjectTest<!>

@Chameleon
enum class <!INVALID_CHAMELEON_CLASS_TARGET!>EnumTest<!> { A }

@Chameleon
annotation class <!INVALID_CHAMELEON_CLASS_TARGET!>AnnotationTest<!>

class Outer {
    @Chameleon
    inner class <!INVALID_CHAMELEON_CLASS_TARGET!>InnerTest<!>

    @Chameleon
    class NestedTest
}
