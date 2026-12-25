package io.github.reactivecircus.chameleon.gradle

import com.autonomousapps.kit.AbstractGradleProject
import com.autonomousapps.kit.AbstractGradleProject.Companion.PLUGIN_UNDER_TEST_VERSION
import com.autonomousapps.kit.GradleProject
import com.autonomousapps.kit.Source
import com.autonomousapps.kit.gradle.Dependency.Companion.testImplementation
import com.autonomousapps.kit.gradle.Plugin

class TestFixture(
    private val sources: List<Source>,
    private val snapshotFunction: String = "test/SnapshotTester.snapshot",
    private val themeVariantEnum: String = "test/ThemeVariant",
) : AbstractGradleProject() {
    fun build(): GradleProject {
        return newGradleProjectBuilder(GradleProject.DslKind.KOTLIN)
            .withRootProject {
                sources = this@TestFixture.sources
                withBuildScript {
                    plugins(listOf(Plugins.KotlinJvm, Plugins.Chameleon))
                    withKotlin(
                        buildString {
                            appendLine(
                                """
                                |tasks.withType<JavaCompile>().configureEach {
                                |    options.release.set(21)
                                |}
                                |
                                |kotlin {
                                |    compilerOptions {
                                |        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
                                |    }
                                |}
                                """.trimMargin(),
                            )
                            appendLine(
                                """
                                |chameleon {
                                |    snapshotFunction.set("$snapshotFunction")
                                |    themeVariantEnum.set("$themeVariantEnum")
                                |}
                                """.trimMargin(),
                            )
                        },
                    )
                    dependencies(
                        testImplementation("org.jetbrains.kotlin:kotlin-test-junit"),
                    )
                }
            }
            .write()
    }
}

private object Plugins {
    val KotlinJvm = Plugin(
        id = "org.jetbrains.kotlin.jvm",
        version = System.getProperty("io.github.reactivecircus.chameleon.gradle.test.kotlin-version"),
    )
    val Chameleon = Plugin(
        id = "io.github.reactivecircus.chameleon",
        version = PLUGIN_UNDER_TEST_VERSION,
    )
}

val SnapshotTesterSource = Source.kotlin(
    """
    |package test
    |
    |class SnapshotTester {
    |    fun snapshot(
    |        themeVariant: ThemeVariant = ThemeVariant.Light,
    |    ) {}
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
    .build()
