Chameleon
=========

A Kotlin compiler plugin that supports generating parameterized snapshot tests for each theme variant.

## How It Works

When a test class is annotated with `@Chameleon`, the compiler plugin performs IR transforms to:
- Transform each `@Test` function into a `private` helper that passes a `themeVariant: ThemeVariant` (enum) parameter to `snapshot` function calls
- Generate a `@Test` function for each enum entry of `ThemeVariant`

Before the IR transform:

```kt
@Chameleon
class SampleTest {
    @get:Rule
    val snapshotTester = SnapshotTester()

    @Test
    fun snapshot_MyUi() {
        snapshotTester.snapshot {
            MyUi()
        }
    }
}
```

After the transform, the IR equivalent of the following will be produced:

```kt
@Chameleon
class SampleTest {
    @get:Rule
    val snapshotTester = SnapshotTester()

    private fun snapshot_MyUi(
        themeVariant: ThemeVariant,
    ) {
        snapshotTester.snapshot(
            themeVariant = themeVariant,
        ) {
            MyUi()
        }
    }

    @Test
    fun `snapshot_MyUi{Light}`() = snapshot_MyUi(themeVariant = ThemeVariant.Light)

    @Test
    fun `snapshot_MyUi{Dark}`() = snapshot_MyUi(themeVariant = ThemeVariant.Dark)
}
```

## Setup

Apply the Chameleon Gradle plugin in `build.gradle.kts`:

```kt
plugins {
    id("io.github.reactivecircus.chameleon")
}
```

Configure the `snapshotFunction` and `themeVariantEnum` to use in the format where the packages are delimited by `/` and the class names are delimited by `.`:

```kt
chameleon {
    snapshotFunction.set("com/example/SnapshotTester.snapshot")
    themeVariantEnum.set("com/example/ThemeVariant")
}
```

The `SnapshotTester` and `ThemeVariant` need to be visible in the test source set of the module:

```kt
class SnapshotTester {
    fun snapshot(
        themeVariant: ThemeVariant = ThemeVariant.Light,
    ) {
        ...
    }
}

enum class ThemeVariant {
    Light,
    Dark,
}
```

## Usage

Annotate the snapshot test class with `@Chameleon`:

```kt
import io.github.reactivecircus.chameleon.runtime.Chameleon

@Chameleon
class ButtonTest {
    val snapshotTester = SnapshotTester()

    @Test
    fun snapshot_Button() {
        snapshotTester.snapshot {
            Button(text = "Button", onClick = {})
        }
    }
}
```

When running the tests, separate tests will be generated for each enum entry of `ThemeVariant`:

```
ButtonTest > snapshot_Button{Light} PASSED
ButtonTest > snapshot_Button{Dark} PASSED
```

`@Test` functions can also declare non-nullable `Boolean` and `Enum` parameters:

```kt
@Chameleon
class SwitchTest {
    val snapshotTester = SnapshotTester()

    @Test
    fun snapshot_Switch(selected: Boolean) {
        snapshotTester.snapshot {
            Switch(selected = selected, onSelectedChange = {})
        }
    }
}
```

```
SwitchTest > snapshot_Switch{Light,selected=false} PASSED
SwitchTest > snapshot_Switch{Light,selected=true} PASSED
SwitchTest > snapshot_Switch{Dark,selected=false} PASSED
SwitchTest > snapshot_Switch{Dark,selected=true} PASSED
```

## IDE Support

To enable rendering diagnostics directly in the IDE:
1. Make sure K2 mode is enabled
2. Set `kotlin.k2.only.bundled.compiler.plugins.enabled` to false in the Registry

## Credit

Test parameterization in Chameleon is inspired by [Burst](https://github.com/cashapp/burst).
