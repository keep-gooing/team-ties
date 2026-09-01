package com.oleshchuk.teamties.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar

@Composable
internal fun AppScreenScaffold(
    showBackButton: Boolean,
    onBackPressed: () -> Unit,
    toolbar: ScreenToolbar,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            if (toolbar is ScreenToolbar.Default) {
                AppToolbar(
                    toolbar = toolbar,
                    showBackButton = showBackButton,
                    onBackPressed = onBackPressed
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            content()
        }
    }
}
