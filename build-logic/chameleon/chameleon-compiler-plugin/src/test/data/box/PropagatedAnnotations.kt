// SNAPSHOT_FUNCTION: /SnapshotTester.snapshot
// THEME_VARIANT_ENUM: /ThemeVariant

import io.github.reactivecircus.chameleon.runtime.Chameleon
import org.junit.Ignore
import org.junit.Test
import java.lang.reflect.Modifier

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class CustomTag(val name: String)

@Chameleon
class ComponentTest {
    val snapshotTester = SnapshotTester()

    @Ignore("temporarily disabled")
    @CustomTag("smoke")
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
    val helper = clazz.getDeclaredMethod("snapshot_Component", ThemeVariant::class.java)
    if (!Modifier.isPrivate(helper.modifiers)) {
        return "Expected private helper"
    }
    if (helper.annotations.isNotEmpty()) {
        return "Expected no annotations on private helper, got ${helper.annotations.toList()}"
    }

    val testMethods = clazz.declaredMethods
        .filter { Modifier.isPublic(it.modifiers) && it.isAnnotationPresent(Test::class.java) }
        .sortedBy { it.name }

    if (testMethods.map { it.name } != listOf("snapshot_Component{Dark}", "snapshot_Component{Light}")) {
        return "Unexpected methods: ${testMethods.map { it.name }}"
    }

    for (method in testMethods) {
        val ignore = method.getAnnotation(Ignore::class.java)
            ?: return "Missing @Ignore on ${method.name}"
        if (ignore.value != "temporarily disabled") {
            return "Unexpected @Ignore value: ${ignore.value}"
        }
        val tag = method.getAnnotation(CustomTag::class.java)
            ?: return "Missing @CustomTag on ${method.name}"
        if (tag.name != "smoke") {
            return "Unexpected @CustomTag value: ${tag.name}"
        }
    }

    return "OK"
}
