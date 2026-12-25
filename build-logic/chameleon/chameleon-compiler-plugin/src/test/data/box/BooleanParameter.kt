// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Test
import java.lang.reflect.Modifier

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()
    val recordedSaved = mutableListOf<Boolean>()

    @Test
    fun snapshot_Component(saved: Boolean) {
        recordedSaved += saved
        snapshotTester.snapshot {
            Component(saved)
        }
    }
}

@Composable
fun Component(saved: Boolean) {}

fun box(): String {
    val clazz = ComponentTest::class.java
    val testMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(Test::class.java) }
        .sortedBy { it.name }

    val expectedNames = listOf(
        "snapshot_Component{Dark,saved=false}",
        "snapshot_Component{Dark,saved=true}",
        "snapshot_Component{Light,saved=false}",
        "snapshot_Component{Light,saved=true}",
    )
    if (testMethods.map { it.name } != expectedNames) {
        return "Expected $expectedNames but got ${testMethods.map { it.name }}"
    }

    val recorded = mutableSetOf<Pair<ThemeVariant, Boolean>>()
    for (method in testMethods) {
        val instance = ComponentTest()
        method.invoke(instance)
        recorded += instance.snapshotTester.snapshots.single() to instance.recordedSaved.single()
    }

    val expected = setOf(
        ThemeVariant.Light to false,
        ThemeVariant.Light to true,
        ThemeVariant.Dark to false,
        ThemeVariant.Dark to true,
    )
    if (recorded != expected) {
        return "Expected $expected but got $recorded"
    }

    return "OK"
}
