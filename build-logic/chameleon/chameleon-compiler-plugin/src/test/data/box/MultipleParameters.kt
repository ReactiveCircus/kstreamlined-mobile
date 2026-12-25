// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Test
import java.lang.reflect.Modifier

enum class UiState {
    Loading,
    Success,
}

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()
    var lastSaved: Boolean? = null
    var lastState: UiState? = null

    @Test
    fun snapshot_Implicit(saved: Boolean, state: UiState) {
        lastSaved = saved
        lastState = state
        snapshotTester.snapshot {
            Component()
        }
    }

    @Test
    fun snapshot_ExplicitDark(saved: Boolean) {
        lastSaved = saved
        snapshotTester.snapshot(themeVariant = ThemeVariant.Dark) {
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

    val implicitMethods = testMethods.filter { it.name.startsWith("snapshot_Implicit_") }
    val explicitMethods = testMethods.filter { it.name.startsWith("snapshot_ExplicitDark_") }

    if (implicitMethods.size != 8) {
        return "Expected 8 implicit methods, got ${implicitMethods.map { it.name }}"
    }
    if (explicitMethods.size != 2) {
        return "Expected 2 explicit methods, got ${explicitMethods.map { it.name }}"
    }

    val recordedImplicit = mutableSetOf<Triple<ThemeVariant, Boolean, UiState>>()
    for (method in implicitMethods) {
        val instance = ComponentTest()
        method.invoke(instance)
        recordedImplicit += Triple(
            instance.snapshotTester.snapshots.single(),
            instance.lastSaved!!,
            instance.lastState!!,
        )
    }
    if (recordedImplicit.size != 8) {
        return "Expected 8 unique implicit combinations, got $recordedImplicit"
    }

    val recordedExplicit = mutableSetOf<Pair<ThemeVariant, Boolean>>()
    for (method in explicitMethods) {
        val instance = ComponentTest()
        method.invoke(instance)
        recordedExplicit += instance.snapshotTester.snapshots.single() to instance.lastSaved!!
    }
    val expectedExplicit = setOf(
        ThemeVariant.Dark to false,
        ThemeVariant.Dark to true,
    )
    if (recordedExplicit != expectedExplicit) {
        return "Expected $expectedExplicit, got $recordedExplicit"
    }

    return "OK"
}
