// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Test
import java.lang.reflect.Modifier

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()

    @Test
    fun snapshot_Component() {
        snapshotTester.snapshot {
            Component()
        }
    }
}

@Composable
fun Component() {}

fun box(): String {
    val clazz = ComponentTest::class.java
    if (clazz.declaredConstructors.size != 1 || clazz.declaredConstructors[0].parameterCount != 0) {
        return "Expected single 0-arg constructor"
    }

    val helper = clazz.getDeclaredMethod("snapshot_Component", ThemeVariant::class.java)
    if (!Modifier.isPrivate(helper.modifiers)) {
        return "Expected snapshot_Component helper to be private"
    }
    if (helper.isAnnotationPresent(Test::class.java)) {
        return "Expected @Test to be stripped from private helper"
    }

    val testMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(Test::class.java) }
        .sortedBy { it.name }

    val expectedNames = listOf("snapshot_Component{Dark}", "snapshot_Component{Light}")
    if (testMethods.map { it.name } != expectedNames) {
        return "Expected $expectedNames but got ${testMethods.map { it.name }}"
    }

    val recorded = mutableMapOf<String, List<ThemeVariant>>()
    for (method in testMethods) {
        val instance = ComponentTest()
        method.invoke(instance)
        recorded[method.name] = instance.snapshotTester.snapshots.toList()
    }

    if (recorded["snapshot_Component{Light}"] != listOf(ThemeVariant.Light)) {
        return "Unexpected Light snapshots: ${recorded["snapshot_Component{Light}"]}"
    }
    if (recorded["snapshot_Component{Dark}"] != listOf(ThemeVariant.Dark)) {
        return "Unexpected Dark snapshots: ${recorded["snapshot_Component{Dark}"]}"
    }

    return "OK"
}
