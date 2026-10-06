@file:OptIn(ExperimentalMaterial3Api::class)

package com.oleshchuk.teamties.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.unit.dp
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
    TopAppBar(
        title = {
            Text(
                text = toolbar.title,
                style = if (showBackButton) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    )
    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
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
            contentDescription = null,
        )
    }
}
