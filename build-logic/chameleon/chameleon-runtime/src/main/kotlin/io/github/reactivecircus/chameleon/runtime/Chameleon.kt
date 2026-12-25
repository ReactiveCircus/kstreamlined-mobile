package io.github.reactivecircus.chameleon.runtime

/**
 * Marks a test class for automatic theme variant injection in snapshot function calls.
 * The compiler plugin generates parameterized tests for each theme variant and automatically injects it
 * into snapshot function calls.
 * `@Test` functions can also declare `Boolean` and `Enum` parameters for additional test parameterization.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
public annotation class Chameleon
