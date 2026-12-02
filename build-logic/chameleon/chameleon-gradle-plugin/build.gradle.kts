import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    `java-gradle-plugin`
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.lint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.testkit)
}

val sharedProps = layout.projectDirectory.file("../gradle.properties").asFile
if (sharedProps.exists()) {
    val props = Properties().apply {
        sharedProps.inputStream().use { load(it) }
    }
    group = props.getProperty("GROUP")
}

gradlePlugin {
    plugins {
        register("chameleon") {
            id = "io.github.reactivecircus.chameleon"
            implementationClass = "io.github.reactivecircus.chameleon.gradle.ChameleonGradlePlugin"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
    explicitApi()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
}

detekt {
    source.setFrom(file("src/"))
    config.setFrom(file("$rootDir/../detekt.yml"))
    buildUponDefaultConfig = true
    parallel = true
}

tasks.withType<Detekt>().configureEach {
    jvmTarget = JvmTarget.JVM_21.target
    reports {
        checkstyle.required.set(false)
        sarif.required.set(false)
        markdown.required.set(false)
    }
}

tasks.withType<Test> {
    systemProperty("io.github.reactivecircus.chameleon.gradle.test.kotlin-version", libs.versions.kotlin.get())
    systemProperty("io.github.reactivecircus.chameleon.gradle.test.burst-version", libs.versions.burst.get())
}

gradleTestKitSupport {
    withSupportLibrary()
}

dependencies {
    // enable Ktlint formatting
    detektPlugins(libs.plugin.detektKtlintWrapper)

    // enable lint checks for Gradle plugins
    lintChecks(libs.androidx.lintGradle)

    compileOnly(libs.plugin.kotlin)

    functionalTestImplementation(libs.kotlin.test.junit)
}
