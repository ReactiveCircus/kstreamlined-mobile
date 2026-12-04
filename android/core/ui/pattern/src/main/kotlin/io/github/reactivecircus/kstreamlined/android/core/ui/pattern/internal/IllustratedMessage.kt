package io.github.reactivecircus.kstreamlined.android.core.ui.pattern.internal

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Text
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme

@Composable
internal fun IllustratedMessage(
    @DrawableRes illustrationResId: Int,
    title: String,
    message: String,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val containerModifier = modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(contentPadding)

    if (isLandscape()) {
        Row(
            modifier = containerModifier,
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = illustrationResId),
                contentDescription = null,
                modifier = Modifier.size(HorizontalIllustrationSize),
            )
            Column(
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = title,
                    style = KSTheme.typography.titleMedium,
                    color = KSTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    style = KSTheme.typography.bodyMedium,
                    color = KSTheme.colorScheme.onBackgroundMuted,
                )
                if (action != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    action()
                }
            }
        }
    } else {
        Column(
            modifier = containerModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = illustrationResId),
                contentDescription = null,
                modifier = Modifier.size(VerticalIllustrationSize),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = KSTheme.typography.titleMedium,
                color = KSTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = KSTheme.typography.bodyMedium,
                color = KSTheme.colorScheme.onBackgroundMuted,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(24.dp))
                action()
            }
        }
    }
}

@Composable
private fun isLandscape(): Boolean {
    val windowInfo = LocalWindowInfo.current
    val isLandscape by remember(windowInfo) {
        computedStateOf {
            val size = windowInfo.containerDpSize
            size.width > size.height
        }
    }
    return isLandscape
}

private val VerticalIllustrationSize = 160.dp
private val HorizontalIllustrationSize = 128.dp
