// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Test
import java.lang.reflect.Modifier

enum class UiState {
    Loading,
    Success,
    Error,
}

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()
    val recordedStates = mutableListOf<UiState>()

    @Test
    fun snapshot_Component(state: UiState) {
        recordedStates += state
        snapshotTester.snapshot {
            Component(state)
        }
    }
}

@Composable
fun Component(state: UiState) {}

fun box(): String {
    val clazz = ComponentTest::class.java
    val testMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(Test::class.java) }
        .sortedBy { it.name }

    val expectedNames = listOf(
        "snapshot_Component{Dark,state=Error}",
        "snapshot_Component{Dark,state=Loading}",
        "snapshot_Component{Dark,state=Success}",
        "snapshot_Component{Light,state=Error}",
        "snapshot_Component{Light,state=Loading}",
        "snapshot_Component{Light,state=Success}",
    )
    if (testMethods.map { it.name } != expectedNames) {
        return "Expected $expectedNames but got ${testMethods.map { it.name }}"
    }

    val recorded = mutableSetOf<Pair<ThemeVariant, UiState>>()
    for (method in testMethods) {
        val instance = ComponentTest()
        method.invoke(instance)
        recorded += instance.snapshotTester.snapshots.single() to instance.recordedStates.single()
    }

    val expected = ThemeVariant.entries.flatMap { theme ->
        UiState.entries.map { state -> theme to state }
    }.toSet()
    if (recorded != expected) {
        return "Expected $expected but got $recorded"
    }

    return "OK"
}
