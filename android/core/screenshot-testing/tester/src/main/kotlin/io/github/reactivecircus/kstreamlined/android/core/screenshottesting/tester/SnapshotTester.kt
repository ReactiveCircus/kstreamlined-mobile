package io.github.reactivecircus.kstreamlined.android.core.screenshottesting.tester

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import app.cash.paparazzi.DeviceConfig.Companion.PIXEL_6
import app.cash.paparazzi.TestName
import com.android.ide.common.rendering.api.SessionParams
import com.android.resources.NightMode
import com.android.resources.ScreenOrientation
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Surface
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.screenshottesting.paparazzi.PaparazziBridge
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

public class SnapshotTester(
    maxPercentDifference: Double = 0.0,
    compileSdkVersion: Int? = null,
) : TestRule, PaparazziBridge(
    deviceConfig = PIXEL_6,
    theme = "android:Theme.Material.Light.NoActionBar",
    renderingMode = SessionParams.RenderingMode.SHRINK,
    maxPercentDifference = maxPercentDifference,
    compileSdkVersion = compileSdkVersion,
) {
    private lateinit var description: Description

    override fun apply(base: Statement, description: Description): Statement {
        this.description = description
        return object : Statement() {
            override fun evaluate() {
                try {
                    base.evaluate()
                } finally {
                    tearDown()
                }
            }
        }
    }

    public fun snapshot(
        addSurface: Boolean = true,
        themeVariant: ThemeVariant = ThemeVariant.Light,
        landscape: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        runPaparazzi(
            testName = description.toTestName(),
            nightMode = when (themeVariant) {
                ThemeVariant.Light -> NightMode.NOTNIGHT
                ThemeVariant.Dark -> NightMode.NIGHT
            },
            screenOrientation = if (landscape) {
                ScreenOrientation.LANDSCAPE
            } else {
                ScreenOrientation.PORTRAIT
            },
        ) {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                KSTheme(darkTheme = themeVariant == ThemeVariant.Dark) {
                    if (addSurface) {
                        Surface {
                            content()
                        }
                    } else {
                        content()
                    }
                }
            }
        }
    }

    private fun Description.toTestName(): TestName {
        val fullQualifiedName = className
        val packageName = fullQualifiedName.substringBeforeLast('.', missingDelimiterValue = "")
        val className = fullQualifiedName.substringAfterLast('.')
        return TestName(packageName, className, methodName.replace('{', '[').replace('}', ']'))
    }
}
