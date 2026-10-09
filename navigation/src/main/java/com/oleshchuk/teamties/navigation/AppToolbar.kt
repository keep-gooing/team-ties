@file:OptIn(ExperimentalMaterial3Api::class)

package com.oleshchuk.teamties.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.navigation.dsl.ContextMenuItem
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import com.oleshchuk.teamties.core.theme.components.LightStatusBarIcons
import com.oleshchuk.teamties.core.theme.material.BrandGradient
import com.oleshchuk.teamties.core.theme.material.BrandIndigo
import com.oleshchuk.teamties.core.theme.material.BrandTealLight
import com.oleshchuk.teamties.core.theme.material.OnBrand
import kotlinx.collections.immutable.ImmutableList

@Composable
fun AppToolbar(
    toolbar: ScreenToolbar.Default,
    showBackButton: Boolean,
    onBackPressed: () -> Unit,
) {
    LightStatusBarIcons()
    Box(
        modifier = Modifier
            .shadow(elevation = 10.dp, shape = ToolbarShape, ambientColor = BrandIndigo, spotColor = BrandIndigo)
            .clip(ToolbarShape)
            .background(BrandGradient)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.92f, 0f),
                        radius = size.height * 1.4f,
                    ),
                    radius = size.height * 1.4f,
                    center = Offset(size.width * 0.92f, 0f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.9f,
                    center = Offset(size.width * 0.08f, size.height * 1.1f),
                )
            },
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!showBackButton) {
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(width = 4.dp, height = 26.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Brush.verticalGradient(listOf(Color.White, BrandTealLight))),
                        )
                    }
                    Text(
                        text = toolbar.title,
                        style = if (showBackButton) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.headlineSmall
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
                titleContentColor = OnBrand,
                navigationIconContentColor = OnBrand,
                actionIconContentColor = OnBrand,
            )
        )
    }
}

private val ToolbarShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)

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
