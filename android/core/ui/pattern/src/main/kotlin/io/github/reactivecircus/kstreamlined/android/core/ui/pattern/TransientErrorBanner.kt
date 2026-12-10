package io.github.reactivecircus.kstreamlined.android.core.ui.pattern

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Icon
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Surface
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Text
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.icon.KSIcons
import io.github.reactivecircus.kstreamlined.android.core.designsystem.preview.PreviewKStreamlined

@Composable
public fun TransientErrorBanner(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.padding(8.dp),
        shape = CircleShape,
        color = KSTheme.colorScheme.surfaceInverse,
        contentColor = KSTheme.colorScheme.onSurfaceInverse,
        elevation = 4.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PulsingErrorDot(
                modifier = Modifier.padding(start = 16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.transient_error_message),
                style = KSTheme.typography.labelMedium,
            )
            DismissButton(
                onClick = onDismiss,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp, end = 8.dp),
            )
        }
    }
}

@Composable
private fun PulsingErrorDot(
    modifier: Modifier = Modifier,
) {
    val dotColor = KSTheme.colorScheme.errorInverse
    val infiniteTransition = rememberInfiniteTransition(label = "ErrorDotPulse")
    val pulseProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = PulseDurationMillis,
                easing = EaseInOutSine,
            ),
        ),
        label = "PulseProgress",
    )

    Canvas(modifier = modifier.size(MaxHaloSize)) {
        val progress = pulseProgress.value
        val haloRadius = lerp(MinHaloSize.toPx(), MaxHaloSize.toPx(), progress) / 2f
        val haloAlpha = lerp(MaxHaloAlpha, MinHaloAlpha, progress)
        drawCircle(
            color = dotColor,
            radius = haloRadius,
            alpha = haloAlpha,
        )
        drawCircle(
            color = dotColor,
            radius = CoreDotSize.toPx() / 2f,
        )
    }
}

private val CoreDotSize = 8.dp
private val MinHaloSize = 8.dp
private val MaxHaloSize = 20.dp
private const val MaxHaloAlpha = 0.75f
private const val MinHaloAlpha = 0.0f
private const val PulseDurationMillis = 1200

@Composable
private fun DismissButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(
                onClick = onClick,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = KSIcons.Close,
            contentDescription = null,
            modifier = Modifier.requiredSize(20.dp),
        )
    }
}

@Composable
@PreviewKStreamlined
private fun PreviewTransientErrorBanner() {
    TransientErrorBanner(
        onDismiss = {},
        modifier = Modifier.padding(8.dp),
    )
}
