package com.oleshchuk.teamties.core.theme.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha

/**
 * Make the composable semi-transparent if [isEnabled] is `false`.
 */
fun Modifier.enabledAlpha(isEnabled: Boolean): Modifier {
    return alpha(if (isEnabled) 1f else 0.4f)
}
