// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Test
import java.lang.reflect.Modifier

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()

    @Test
    fun snapshot_DefaultTheme() {
        snapshotTester.snapshot {
            Component()
        }
    }

    @Test
    fun snapshot_ExplicitDark() {
        snapshotTester.snapshot(addSurface = false, themeVariant = ThemeVariant.Dark) {
            Component()
        }
    }
}

@Composable
fun Component() {}

fun box(): String {
    val clazz = ComponentTest::class.java
    val testMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(Test::class.java) }
        .sortedBy { it.name }

    val expectedNames = listOf(
        "snapshot_DefaultTheme{Dark}",
        "snapshot_DefaultTheme{Light}",
        "snapshot_ExplicitDark",
    )
    if (testMethods.map { it.name } != expectedNames) {
        return "Expected $expectedNames but got ${testMethods.map { it.name }}"
    }

    val recorded = mutableMapOf<String, List<ThemeVariant>>()
    for (method in testMethods) {
        val instance = ComponentTest()
        method.invoke(instance)
        recorded[method.name] = instance.snapshotTester.snapshots.toList()
    }

    if (recorded["snapshot_DefaultTheme{Light}"] != listOf(ThemeVariant.Light)) {
        return "Unexpected DefaultTheme_Light: ${recorded["snapshot_DefaultTheme{Light}"]}"
    }
    if (recorded["snapshot_DefaultTheme{Dark}"] != listOf(ThemeVariant.Dark)) {
        return "Unexpected DefaultTheme_Dark: ${recorded["snapshot_DefaultTheme{Dark}"]}"
    }
    if (recorded["snapshot_ExplicitDark"] != listOf(ThemeVariant.Dark)) {
        return "Unexpected ExplicitDark: ${recorded["snapshot_ExplicitDark"]}"
    }

    return "OK"
}
