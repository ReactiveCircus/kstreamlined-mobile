@file:Suppress("FunctionName")

package io.github.reactivecircus.chameleon.gradle

import com.autonomousapps.kit.GradleBuilder.build
import com.autonomousapps.kit.GradleBuilder.buildAndFail
import com.autonomousapps.kit.Source
import com.autonomousapps.kit.utils.rootBuildDir
import org.gradle.testkit.runner.TaskOutcome
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ChameleonGradlePluginTest {
    @Test
    fun `generates parameterized tests for each ThemeVariant`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |import io.github.reactivecircus.chameleon.runtime.Chameleon
                    |import kotlin.test.Test
                    |
                    |@Chameleon
                    |class SampleTest {
                    |    private val snapshotTester = SnapshotTester()
                    |
                    |    @Test
                    |    fun test() {
                    |        snapshotTester.snapshot()
                    |    }
                    |}
                    """.trimMargin(),
                )
                    .withPath(
                        packagePath = "test",
                        className = "SampleTest",
                    )
                    .withSourceSet("test")
                    .build(),
                SnapshotTesterSource,
            ),
        ).build()

        val result = build(project.rootDir, ":test")

        assertEquals(TaskOutcome.SUCCESS, result.task(":test")?.outcome)

        val reportFiles = project.rootBuildDir().walkTopDown().filter {
            it.isFile && it.path.contains("test-results/test/") && it.extension == "xml"
        }.toList()

        assertEquals(listOf("TEST-test.SampleTest.xml"), reportFiles.map { it.name })
        val reportXml = reportFiles.single().readText()
        assertContains(reportXml, """<testcase name="test{Light}" classname="test.SampleTest"""")
        assertContains(reportXml, """<testcase name="test{Dark}" classname="test.SampleTest"""")
    }

    @Test
    fun `does not generate parameterized tests when snapshot function calls already have ThemeVariant argument`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |import io.github.reactivecircus.chameleon.runtime.Chameleon
                    |import kotlin.test.Test
                    |
                    |@Chameleon
                    |class SampleTest {
                    |    private val snapshotTester = SnapshotTester()
                    |
                    |    @Test
                    |    fun test() {
                    |        snapshotTester.snapshot(themeVariant = ThemeVariant.Dark)
                    |    }
                    |}
                    """.trimMargin(),
                )
                    .withPath(
                        packagePath = "test",
                        className = "SampleTest",
                    )
                    .withSourceSet("test")
                    .build(),
                SnapshotTesterSource,
            ),
        ).build()

        val result = build(project.rootDir, ":test")

        assertEquals(TaskOutcome.SUCCESS, result.task(":test")?.outcome)

        val reportFiles = project.rootBuildDir().walkTopDown().filter {
            it.isFile && it.path.contains("test-results/test/") && it.extension == "xml"
        }.toList()

        assertEquals(listOf("TEST-test.SampleTest.xml"), reportFiles.map { it.name })
        val reportXml = reportFiles.single().readText()
        assertContains(reportXml, """<testcase name="test" classname="test.SampleTest"""")
    }

    @Test
    fun `generates parameterized tests for Boolean and Enum function parameters`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |import io.github.reactivecircus.chameleon.runtime.Chameleon
                    |import kotlin.test.Test
                    |
                    |enum class State {
                    |    A,
                    |    B,
                    |}
                    |
                    |@Chameleon
                    |class SampleTest {
                    |    private val snapshotTester = SnapshotTester()
                    |
                    |    @Test
                    |    fun test(flag: Boolean, state: State) {
                    |        snapshotTester.snapshot()
                    |    }
                    |}
                    """.trimMargin(),
                )
                    .withPath(
                        packagePath = "test",
                        className = "SampleTest",
                    )
                    .withSourceSet("test")
                    .build(),
                SnapshotTesterSource,
            ),
        ).build()

        val result = build(project.rootDir, ":test")

        assertEquals(TaskOutcome.SUCCESS, result.task(":test")?.outcome)

        val reportFiles = project.rootBuildDir().walkTopDown().filter {
            it.isFile && it.path.contains("test-results/test/") && it.extension == "xml"
        }.toList()

        assertEquals(listOf("TEST-test.SampleTest.xml"), reportFiles.map { it.name })
        val reportXml = reportFiles.single().readText()
        val testCaseCount = Regex("<testcase ").findAll(reportXml).count()
        val expectedTestCaseCount = 8
        assertEquals(expectedTestCaseCount, testCaseCount)
        assertContains(reportXml, """<testcase name="test{Light,flag=false,state=A}" classname="test.SampleTest"""")
        assertContains(reportXml, """<testcase name="test{Dark,flag=true,state=B}" classname="test.SampleTest"""")
    }

    @Test
    fun `build fails when Chameleon class has primary constructor parameters`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |import io.github.reactivecircus.chameleon.runtime.Chameleon
                    |
                    |@Chameleon
                    |class SampleTest(val value: Int)
                    """.trimMargin(),
                )
                    .withPath(packagePath = "test", className = "SampleTest")
                    .withSourceSet("test")
                    .build(),
                SnapshotTesterSource,
            ),
        ).build()

        val result = buildAndFail(project.rootDir, ":test")

        assertContains(result.output, "`@Chameleon` class `SampleTest` must not have primary constructor parameters.")
    }

    @Test
    fun `build fails when Test function has unsupported parameter type`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |import io.github.reactivecircus.chameleon.runtime.Chameleon
                    |import kotlin.test.Test
                    |
                    |@Chameleon
                    |class SampleTest {
                    |    @Test
                    |    fun test(unsupported: String) {}
                    |}
                    """.trimMargin(),
                )
                    .withPath(packagePath = "test", className = "SampleTest")
                    .withSourceSet("test")
                    .build(),
                SnapshotTesterSource,
            ),
        ).build()

        val result = buildAndFail(project.rootDir, ":test")

        assertContains(
            result.output,
            "Parameter `unsupported` of `@Test` function `test` in `@Chameleon` class has unsupported type `String`.",
        )
    }

    @Test
    fun `build fails when snapshotFunction does not exist`() {
        val project = TestFixture(
            sources = listOf(SnapshotTesterSource),
            snapshotFunction = "test/SnapshotTester.nonExistent",
        ).build()

        val result = buildAndFail(project.rootDir, ":test")

        assertContains(result.output, "e: Could not find snapshot function <test/SnapshotTester.nonExistent>.")
    }

    @Test
    fun `build fails when themeVariant does not exist`() {
        val project = TestFixture(
            sources = listOf(SnapshotTesterSource),
            themeVariantEnum = "test/NonExistentThemeVariant",
        ).build()

        val result = buildAndFail(project.rootDir, ":test")

        assertContains(result.output, "e: Could not find theme variant enum class <test/NonExistentThemeVariant>.")
    }

    @Test
    fun `build fails when themeVariant is not an enum`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |class SnapshotTester {
                    |    fun snapshot(
                    |        themeVariant: ThemeVariant,
                    |    ) {}
                    |}
                    |
                    |class ThemeVariant
                    """.trimMargin(),
                )
                    .withPath(packagePath = "test", className = "SnapshotTester")
                    .withSourceSet("test")
                    .build(),
            ),
        ).build()

        val result = buildAndFail(project.rootDir, ":test")

        assertContains(result.output, "e: <test/ThemeVariant> is not an enum.")
    }

    @Test
    fun `build fails when themeVariant is not a parameter of the snapshotFunction`() {
        val project = TestFixture(
            sources = listOf(
                Source.kotlin(
                    """
                    |package test
                    |
                    |class SnapshotTester {
                    |    fun snapshot() {}
                    |}
                    |
                    |enum class ThemeVariant {
                    |    Light,
                    |    Dark,
                    |}
                    """.trimMargin(),
                )
                    .withPath(packagePath = "test", className = "SnapshotTester")
                    .withSourceSet("test")
                    .build(),
            ),
        ).build()

        val result = buildAndFail(project.rootDir, ":test")

        assertContains(
            result.output,
            "e: Theme variant enum <test/ThemeVariant> is not a parameter of snapshot function <test/SnapshotTester.snapshot>.",
        )
    }
}
