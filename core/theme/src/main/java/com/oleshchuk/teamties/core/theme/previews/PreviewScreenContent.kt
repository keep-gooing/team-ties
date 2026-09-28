package com.oleshchuk.teamties.core.theme.previews

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.theme.material.MessengerTheme

@Composable
fun PreviewScreenContent(
    content: @Composable () -> Unit
) {
    MessengerTheme {
        Surface(Modifier.fillMaxSize()) {
            content()
        }
    }
}
