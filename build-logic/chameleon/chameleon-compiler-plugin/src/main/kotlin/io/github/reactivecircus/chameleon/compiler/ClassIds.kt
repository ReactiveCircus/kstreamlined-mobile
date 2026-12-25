package io.github.reactivecircus.chameleon.compiler

import org.jetbrains.kotlin.name.ClassId

internal object ClassIds {
    object Chameleon {
        val Annotation = ClassId.fromString("io/github/reactivecircus/chameleon/runtime/Chameleon")
    }

    object JUnit {
        val Test = ClassId.fromString("org/junit/Test")
    }

    object KotlinTest {
        val Test = ClassId.fromString("kotlin/test/Test")
    }
}
