package com.oleshchuk.teamties.core.theme.components

import androidx.annotation.FloatRange
import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.max

/**
 * Center the [text] and fit it into the component. The text is auto-scaled
 * depending on component size.
 *
 * The size must be explicitly set by [modifier].
 */
@Composable
fun AutoScaledText(
    text: String,
    color: Color = LocalContentColor.current,
    @FloatRange(from = 0.1, to = 1.0) fraction: Float = 0.7f,
    modifier: Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val textLayoutResult = textMeasurer.measure(text)
    Canvas(
        modifier = modifier,
    ) {
        val containerMinDimension = size.minDimension
        val textMaxDimension = textLayoutResult.size.run { max(width, height) }
        val scaleFactor = containerMinDimension / textMaxDimension
        scale(
            scale = scaleFactor * fraction
        ) {
            drawText(
                textLayoutResult = textLayoutResult,
                color = color,
                topLeft = Offset(
                    x = size.center.x - textLayoutResult.size.width / 2,
                    y = size.center.y - textLayoutResult.size.height / 2,
                )
            )
        }
    }
}
