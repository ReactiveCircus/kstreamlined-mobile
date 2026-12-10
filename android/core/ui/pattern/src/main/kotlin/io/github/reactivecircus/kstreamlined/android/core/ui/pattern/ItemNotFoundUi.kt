package io.github.reactivecircus.kstreamlined.android.core.ui.pattern

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.designsystem.preview.PreviewKStreamlined
import io.github.reactivecircus.kstreamlined.android.core.ui.pattern.internal.IllustratedMessage

@Composable
public fun ItemNotFoundUi(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
) {
    IllustratedMessage(
        illustrationResId = if (KSTheme.colorScheme.isDark) {
            R.drawable.ill_item_not_found_dark
        } else {
            R.drawable.ill_item_not_found_light
        },
        title = stringResource(id = R.string.content_not_found_title),
        message = stringResource(id = R.string.content_not_found_message),
        contentPadding = contentPadding,
        modifier = modifier,
    )
}

@Composable
@PreviewKStreamlined
private fun PreviewItemNotFoundUi() {
    ItemNotFoundUi()
}
