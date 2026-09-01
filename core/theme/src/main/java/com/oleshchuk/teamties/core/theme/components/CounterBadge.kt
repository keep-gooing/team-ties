package com.oleshchuk.teamties.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.theme.Dimens

@Composable
fun CounterBadge(
    count: Int,
) {
    val counterText = count
        .takeIf { it < 10 }
        ?.toString()
        ?: "9+"
    AutoScaledText(
        text = counterText,
        color = MaterialTheme.colorScheme.onPrimaryFixed,
        fraction = 0.6f,
        modifier = Modifier
            .size(Dimens.BadgeMediumSize)
            .background(
                color = MaterialTheme.colorScheme.primaryFixedDim,
                shape = CircleShape,
            )
    )
}