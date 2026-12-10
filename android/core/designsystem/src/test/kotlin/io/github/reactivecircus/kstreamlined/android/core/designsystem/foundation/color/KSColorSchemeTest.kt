package io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.color

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.reactivecircus.chameleon.runtime.Chameleon
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Surface
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Text
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.screenshottesting.tester.SnapshotTester
import org.junit.Rule
import org.junit.Test

@Chameleon
class KSColorSchemeTest {
    @get:Rule
    val snapshotTester = SnapshotTester()

    @Test
    fun snapshot_accent() {
        snapshotTester.snapshot {
            Column {
                with(KSTheme.colorScheme) {
                    Swatch("accent", accent)
                    Swatch("accentStrong", accentStrong)
                    Swatch("accentSoft", accentSoft)
                    Swatch("onAccent", onAccent)
                    Swatch("onAccentMuted", onAccentMuted)
                }
            }
        }
    }

    @Test
    fun snapshot_background() {
        snapshotTester.snapshot {
            Column {
                with(KSTheme.colorScheme) {
                    Swatch("background", background)
                    Swatch("onBackground", onBackground)
                    Swatch("onBackgroundMuted", onBackgroundMuted)
                }
            }
        }
    }

    @Test
    fun snapshot_surface() {
        snapshotTester.snapshot {
            Column {
                with(KSTheme.colorScheme) {
                    Swatch("surface", surface)
                    Swatch("surfaceMuted", surfaceMuted)
                    Swatch("surfaceAccent", surfaceAccent)
                    Swatch("onSurfaceAccent", onSurfaceAccent)
                    Swatch("surfaceInverse", surfaceInverse)
                    Swatch("surfaceInverseMuted", surfaceInverseMuted)
                    Swatch("surfaceInverseRaised", surfaceInverseRaised)
                    Swatch("onSurfaceInverse", onSurfaceInverse)
                    Swatch("onSurfaceInverseMuted", onSurfaceInverseMuted)
                    Swatch("onSurfaceInverseFaint", onSurfaceInverseFaint)
                }
            }
        }
    }

    @Test
    fun snapshot_youtube() {
        snapshotTester.snapshot {
            Column {
                with(KSTheme.colorScheme) {
                    Swatch("surfaceYouTube", surfaceYouTube)
                    Swatch("onSurfaceYouTube", onSurfaceYouTube)
                    Swatch("onSurfaceYouTubeMuted", onSurfaceYouTubeMuted)
                }
            }
        }
    }

    @Test
    fun snapshot_border() {
        snapshotTester.snapshot {
            Column {
                with(KSTheme.colorScheme) {
                    Swatch("border", border)
                    Swatch("borderMuted", borderMuted)
                    Swatch("borderInverse", borderInverse)
                }
            }
        }
    }

    @Test
    fun snapshot_error() {
        snapshotTester.snapshot {
            Column {
                with(KSTheme.colorScheme) {
                    Swatch("errorInverse", errorInverse)
                }
            }
        }
    }

    @Test
    fun snapshot_brandGradient() {
        snapshotTester.snapshot(addSurface = false) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Brush.horizontalGradient(KSTheme.colorScheme.brandGradient))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "brandGradient",
                    style = KSTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
    }

    @Composable
    private fun Swatch(label: String, color: Color) {
        val onColor = if (color.luminance() < 0.5f) Color.White else Color.Black
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            color = color,
            contentColor = onColor,
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                Text(
                    text = label,
                    style = KSTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    }
}
