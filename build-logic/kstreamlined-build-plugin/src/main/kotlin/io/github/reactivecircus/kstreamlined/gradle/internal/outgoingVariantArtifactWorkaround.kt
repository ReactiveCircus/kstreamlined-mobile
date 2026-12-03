package io.github.reactivecircus.kstreamlined.gradle.internal

import org.gradle.api.Project
import org.gradle.api.artifacts.ConfigurablePublishArtifact

/**
 * Workaround for AGP leaving coordinates unset on secondary outgoing variant artifacts,
 * which causes Gradle to eagerly realize their producing tasks during dependency resolution.
 *
 * See:
 * - https://issuetracker.google.com/issues/592590040
 * - https://github.com/gradle/gradle/pull/40080
 * - https://android-review.googlesource.com/c/platform/tools/base/+/4484415
 */
internal fun Project.configureOutgoingVariantArtifactCoordinates() {
    configurations.configureEach { config ->
        if (!config.isCanBeConsumed) return@configureEach
        config.outgoing.variants.configureEach { variant ->
            val artifactType = variant.name.substringBefore("-A")
            val extension = resolveAgpArtifactExtension(artifactType) ?: return@configureEach
            variant.artifacts.configureEach { artifact ->
                if (artifact is ConfigurablePublishArtifact) {
                    artifact.name = artifactType
                    artifact.extension = extension
                    artifact.classifier = null
                }
            }
        }
    }
}

private fun resolveAgpArtifactExtension(artifactType: String): String? = when {
    artifactType in knownAgpFileExtensions -> knownAgpFileExtensions.getValue(artifactType)
    artifactType.startsWith("android-") && artifactType.endsWith("-jar") -> "jar"
    artifactType.startsWith("android-") -> artifactType
    else -> null
}

private val knownAgpFileExtensions = mapOf(
    "android-classes-jar" to "jar",
    "android-java-res" to "jar",
    "android-lint" to "jar",
    "jar" to "jar",
    "r-class-jar" to "jar",
    "android-lint-local-aar" to "aar",
    "android-aar-metadata" to "properties",
    "android-lint-model-metadata" to "properties",
    "android-art-profile" to "txt",
    "android-public-res" to "txt",
    "android-res-source-set-mapping" to "txt",
    "android-symbol" to "txt",
    "android-symbol-with-package-name" to "txt",
    "supported-locale-list" to "txt",
    "android-manifest" to "xml",
    "android-navigation-json" to "json",
)
