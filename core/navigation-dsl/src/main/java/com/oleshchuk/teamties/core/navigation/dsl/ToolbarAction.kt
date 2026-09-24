package com.oleshchuk.teamties.core.navigation.dsl

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.collections.immutable.ImmutableList

@Immutable
sealed class ToolbarAction {

    abstract val icon: ImageVector

    @Immutable
    data class Default(
        override val icon: ImageVector,
        val onClick: () -> Unit,
    ) : ToolbarAction()

    @Immutable
    data class ContextMenu(
        override val icon: ImageVector,
        val items: ImmutableList<ContextMenuItem>,
    ) : ToolbarAction()

}
