enableFeaturePreview("NO_IMPLICIT_LOOKUP_IN_PARENT_PROJECTS")

@Suppress("UnstableApiUsage")
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google.android")
                includeGroupAndSubgroups("com.google.firebase")
                includeGroupAndSubgroups("com.google.gms")
                includeGroup("com.google.testing.platform")
            }
        }
        gradlePluginPortal {
            content {
                includeGroupAndSubgroups("com.gradle")
                includeGroupAndSubgroups("org.gradle")
            }
        }
        mavenCentral()
        // TODO remove once upgraded to Metro 1.7.0.
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            content {
                includeGroup("dev.zacsweers.metro")
            }
        }
    }

    fun extractVersionFromCatalog(key: String) = file("$rootDir/gradle/libs.versions.toml")
        .readLines()
        .first { it.contains(key) }
        .substringAfter("=")
        .trim()
        .removeSurrounding("\"")

    plugins {
        id("com.gradle.develocity") version extractVersionFromCatalog("gradle-develocityPlugin")
        id("org.gradle.toolchains.foojay-resolver-convention") version extractVersionFromCatalog("gradle-toolchainsResolverPlugin")
        id("com.android.settings") version extractVersionFromCatalog("androidGradlePlugin")
    }
}

includeBuild("build-logic")

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        google {
            content {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google.android")
                includeGroupAndSubgroups("com.google.firebase")
                includeGroupAndSubgroups("com.google.gms")
                includeGroup("com.google.testing.platform")
            }
        }
        mavenCentral()
        // TODO remove once upgraded to Metro 1.7.0.
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            content {
                includeGroup("dev.zacsweers.metro")
            }
        }
    }
}

plugins {
    id("com.gradle.develocity")
    id("org.gradle.toolchains.foojay-resolver-convention")
    id("com.android.settings")
    id("kstreamlined.settings")
}

rootProject.name = "kstreamlined-mobile"

includeKmpProjects(
    ":kmp:app-info",
    ":kmp:capsule:inject",
    ":kmp:capsule:runtime",
    ":kmp:capsule:testing",
    ":kmp:database",
    ":kmp:database-testing",
    ":kmp:datastore-testing",
    ":kmp:feed-datasource",
    ":kmp:feed-model",
    ":kmp:feed-sync:common",
    ":kmp:feed-sync:runtime",
    ":kmp:feed-sync:testing",
    ":kmp:network-monitor:common",
    ":kmp:network-monitor:runtime",
    ":kmp:network-monitor:testing",
    ":kmp:presentation:content-viewer",
    ":kmp:presentation:feed-selection",
    ":kmp:presentation:home",
    ":kmp:presentation:kotlin-weekly-issue",
    ":kmp:presentation:kotlin-youtube-video",
    ":kmp:presentation:saved-for-later",
    ":kmp:presentation:settings",
    ":kmp:presentation:talking-kotlin-episode",
    ":kmp:presentation:tldr-summary",
    ":kmp:pretty-time",
    ":kmp:remote:common",
    ":kmp:remote:cloud",
    ":kmp:remote:edge",
    ":kmp:remote:mock",
    ":kmp:remote:testing",
    ":kmp:settings-datasource",
    ":kmp:settings-model",
)

includeAndroidProjects(
    ":app",
    ":benchmark",
    ":feature:content-viewer:api",
    ":feature:content-viewer:impl",
    ":feature:feed-selection:api",
    ":feature:feed-selection:impl",
    ":feature:home",
    ":feature:kotlin-weekly-issue:api",
    ":feature:kotlin-weekly-issue:impl",
    ":feature:kotlin-youtube-video:api",
    ":feature:kotlin-youtube-video:impl",
    ":feature:licenses:api",
    ":feature:licenses:impl",
    ":feature:saved-for-later",
    ":feature:settings:api",
    ":feature:settings:impl",
    ":feature:talking-kotlin-episode:api",
    ":feature:talking-kotlin-episode:impl",
    ":feature:tldr-summary:api",
    ":feature:tldr-summary:impl",
    ":core:designsystem",
    ":core:display",
    ":core:launcher",
    ":core:route-metadata",
    ":core:scheduled-work",
    ":core:screenshot-testing:tester",
    ":core:screenshot-testing:paparazzi",
    ":core:ui:feed",
    ":core:ui:markdown",
    ":core:ui:pattern",
    ":core:ui:util",
    ":core:web",
)

private fun includeKmpProjects(vararg projectPaths: String) {
    include(*projectPaths)
}

private fun includeAndroidProjects(vararg projectPaths: String) {
    if (startParameter.taskNames.any { it.endsWith("XCFramework") }) return
    include(*projectPaths)
    // redirect all project directories (including intermediate parents) under `android/`
    projectPaths
        .flatMap { path ->
            val segments = path.removePrefix(":").split(":")
            (1..segments.size).map { i -> ":" + segments.subList(0, i).joinToString(":") }
        }
        .forEach { project(it).projectDir = file("android${it.replace(":", "/")}") }
}

develocity {
    buildScan {
        termsOfUseUrl = "https://gradle.com/help/legal-terms-of-use"
        termsOfUseAgree = "yes"
        publishing.onlyIf {
            System.getenv("CI") == "true"
        }
    }
}

android {
    // TODO remove once https://issuetracker.google.com/issues/601236899 is fixed.
    r8 {
        version = "9.7.0-alpha02"
    }
    execution {
        profiles {
            create("local") {
                r8 {
                    jvmOptions += "-Xms8g -Xmx8g -XX:MetaspaceSize=1g -XX:SoftRefLRUPolicyMSPerMB=1 -XX:+UseParallelGC -XX:+HeapDumpOnOutOfMemoryError -XX:+UnlockExperimentalVMOptions".split(" ")
                    runInSeparateProcess = true
                }
            }
            create("ci") {
                r8 {
                    jvmOptions += "-Xms4g -Xmx4g -XX:MetaspaceSize=1g -XX:SoftRefLRUPolicyMSPerMB=1 -XX:+UseParallelGC -XX:+HeapDumpOnOutOfMemoryError -XX:+UnlockExperimentalVMOptions".split(" ")
                    runInSeparateProcess = true
                }
            }
            defaultProfile = "local"
        }
    }
}

buildCache {
    remote<HttpBuildCache> {
        val buildCacheUrl = envOrProp(("KS_REMOTE_BUILD_CACHE_URL"))
        isEnabled = buildCacheUrl.isPresent
        if (buildCacheUrl.isPresent) {
            url = uri(buildCacheUrl.get())
            credentials {
                username = envOrProp("KS_REMOTE_BUILD_CACHE_USERNAME").orNull
                password = envOrProp("KS_REMOTE_BUILD_CACHE_PASSWORD").orNull
            }
            isPush = System.getenv("CI") == "true" && System.getenv("GITHUB_REF") == "refs/heads/main"
        }
    }
}

private fun Settings.envOrProp(name: String): Provider<String> =
    providers.environmentVariable(name).orElse(providers.gradleProperty(name))
