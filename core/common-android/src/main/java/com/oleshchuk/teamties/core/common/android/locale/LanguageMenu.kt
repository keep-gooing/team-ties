package com.oleshchuk.teamties.core.common.android.locale

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.ToolbarScope

fun ToolbarScope.languageMenu(context: Context) {
    contextMenuAction {
        icon = Icons.Default.Language
        val current = AppLanguage.current()
        AppLanguage.entries.forEach { language ->
            item {
                title = if (language == current) "✓ ${language.displayName}" else language.displayName
                onClick = { AppLanguage.switchTo(context, language) }
            }
        }
    }
}
