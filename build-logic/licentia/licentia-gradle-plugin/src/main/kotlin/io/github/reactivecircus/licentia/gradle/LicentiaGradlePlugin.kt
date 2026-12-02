package io.github.reactivecircus.licentia.gradle

import app.cash.licensee.LicenseeTask
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import java.util.Locale

public class LicentiaGradlePlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val licentiaExtension = target.extensions.create(
            LicentiaExtension::class.java,
            "licentia",
            LicentiaExtensionImpl::class.java,
        ) as LicentiaExtensionImpl
        var androidAppPluginApplied = false
        var licenseePluginApplied = false
        pluginManager.withPlugin("com.android.application") {
            androidAppPluginApplied = true
            pluginManager.withPlugin("app.cash.licensee") {
                licenseePluginApplied = true
                extensions.configure(ApplicationAndroidComponentsExtension::class.java) { extension ->
                    extension.onVariants { variant ->
                        val generateLicensesInfoSource = tasks.register(
                            "generateLicensesInfoSource${variant.name.capitalize()}",
                            GenerateLicensesInfoSource::class.java,
                        ) { task ->
                            task.group = "Licentia"
                            task.description = getTaskDescription(variant.name)
                            task.packageName.set(variant.namespace.map { "$it.licentia" })
                            task.artifactsJsonFile.set(
                                tasks.withType(LicenseeTask::class.java)
                                    .named { it.endsWith(variant.name, ignoreCase = true) }.single()
                                    .jsonOutput,
                            )
                            task.outputDir.set(layout.buildDirectory.dir("generated/source/licentia/${variant.name}"))
                        }
                        variant.sources.kotlin!!.addGeneratedSourceDirectory(
                            generateLicensesInfoSource,
                            GenerateLicensesInfoSource::outputDir,
                        )
                        // automatically run the GenerateLicensesInfoSource task
                        // for the specified variant on Gradle Sync
                        if (variant.name == licentiaExtension.variantForCodegenOnSync) {
                            target.tasks.maybeCreate("prepareKotlinIdeaImport")
                                .dependsOn(generateLicensesInfoSource)
                        }
                    }
                }
            }
            dependencies.add("implementation", "io.github.reactivecircus.licentia:licentia-runtime")
        }
        afterEvaluate {
            check(androidAppPluginApplied) {
                "Licentia requires the `com.android.application` plugin to be applied to the same project," +
                    " it's missing in $displayName."
            }
            check(licenseePluginApplied) {
                "Licentia requires the `app.cash.licensee` plugin to be applied to the same project," +
                    " it's missing in $displayName."
            }
        }
    }

    private fun getTaskDescription(variantName: String): String =
        "Generates `LicencesInfo` implementation from Licensee plugin's Json report for the $variantName variant."
}

private fun String.capitalize(): String {
    return replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}
