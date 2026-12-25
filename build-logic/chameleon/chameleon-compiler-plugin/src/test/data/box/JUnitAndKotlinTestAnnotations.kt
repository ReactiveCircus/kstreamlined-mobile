// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import java.lang.reflect.Modifier

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()

    @org.junit.Test
    fun snapshot_JUnit() {
        snapshotTester.snapshot {
            Component()
        }
    }

    @kotlin.test.Test
    fun snapshot_KotlinTest() {
        snapshotTester.snapshot {
            Component()
        }
    }
}

@Composable
fun Component() {}

fun box(): String {
    val clazz = ComponentTest::class.java
    val junitMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(org.junit.Test::class.java) }
        .map { it.name }
        .sorted()
    val kotlinTestMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(kotlin.test.Test::class.java) }
        .map { it.name }
        .sorted()

    if (junitMethods != listOf("snapshot_JUnit{Dark}", "snapshot_JUnit{Light}")) {
        return "Unexpected JUnit methods: $junitMethods"
    }
    if (kotlinTestMethods != listOf("snapshot_KotlinTest{Dark}", "snapshot_KotlinTest{Light}")) {
        return "Unexpected kotlin.test methods: $kotlinTestMethods"
    }

    return "OK"
}
