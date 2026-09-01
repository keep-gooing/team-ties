package com.oleshchuk.teamties.core.theme.previews

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview

private const val LongDimension = 800
private const val ShortDimension = 400

/**
 * Custom preview annotation that renders screens in 4 different variants:
 * - light theme, portrait orientation
 * - light theme, landscape orientation
 * - dark theme, portrait orientation
 * - dark theme, landscape orientation
 */
@Preview(showBackground = true, widthDp = ShortDimension, heightDp = LongDimension)
@Preview(showBackground = true, widthDp = LongDimension, heightDp = ShortDimension)
@Preview(showBackground = true, widthDp = ShortDimension, heightDp = LongDimension, uiMode = UI_MODE_NIGHT_YES)
@Preview(showBackground = true, widthDp = LongDimension, heightDp = ShortDimension, uiMode = UI_MODE_NIGHT_YES)
annotation class ScreenPreview
