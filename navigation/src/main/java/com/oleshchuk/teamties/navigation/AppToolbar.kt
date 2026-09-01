@file:OptIn(ExperimentalMaterial3Api::class)

package com.oleshchuk.teamties.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.oleshchuk.teamties.core.navigation.dsl.ContextMenuItem
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import kotlinx.collections.immutable.ImmutableList

@Composable
fun AppToolbar(
    toolbar: ScreenToolbar.Default,
    showBackButton: Boolean,
    onBackPressed: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                text = toolbar.title,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(
                    onClick = onBackPressed
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "navigate-up"
                    )
                }
            }
        },
        actions = {
            toolbar.actions.forEach { action ->
                when (action) {
                    is ToolbarAction.Default -> {
                        ToolbarActionButton(action.icon, action.onClick)
                    }
                    is ToolbarAction.ContextMenu -> {
                        ToolbarContextMenuActionButton(action.icon, action.items)
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
        )
    )
}

@Composable
private fun ToolbarContextMenuActionButton(
    icon: ImageVector,
    items: ImmutableList<ContextMenuItem>,
) {
    var isExpanded by remember { mutableStateOf(false) }
    Box {
        ToolbarActionButton(
            icon = icon,
            onClick = {
                isExpanded = true
            }
        )
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = {
                isExpanded = false
            }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.title) },
                    onClick = {
                        item.onClick()
                        isExpanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ToolbarActionButton(
    icon: ImageVector,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            tint = MaterialTheme.colorScheme.onPrimary,
            contentDescription = null,
        )
    }
}
