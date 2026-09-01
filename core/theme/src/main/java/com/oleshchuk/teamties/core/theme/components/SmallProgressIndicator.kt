package com.oleshchuk.teamties.core.theme.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A smaller variant of default [CircularProgressIndicator].
 */
@Composable
fun SmallProgressIndicator(modifier: Modifier = Modifier) {
    CircularProgressIndicator(modifier.size(32.dp))
}
