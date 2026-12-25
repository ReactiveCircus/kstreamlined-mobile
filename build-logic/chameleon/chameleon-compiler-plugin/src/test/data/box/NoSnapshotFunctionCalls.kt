// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Test
import java.lang.reflect.Modifier

@Chameleon
class ComponentTest {
    var executions = 0

    @Test
    fun foo() {
        executions++
        Foo()
    }
}

fun Foo() {}

fun box(): String {
    val clazz = ComponentTest::class.java
    val testMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(Test::class.java) }
    if (testMethods.map { it.name } != listOf("foo")) {
        return "Expected [foo] but got ${testMethods.map { it.name }}"
    }

    val instance = ComponentTest()
    testMethods.single().invoke(instance)
    if (instance.executions != 1) {
        return "Expected 1 execution but got ${instance.executions}"
    }

    return "OK"
}
