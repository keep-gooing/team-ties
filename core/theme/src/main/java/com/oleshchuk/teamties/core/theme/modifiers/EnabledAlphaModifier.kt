package com.oleshchuk.teamties.core.theme.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha

fun Modifier.enabledAlpha(isEnabled: Boolean): Modifier {
    return alpha(if (isEnabled) 1f else 0.4f)
}
