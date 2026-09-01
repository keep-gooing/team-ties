package com.oleshchuk.teamties.core.navigation.dsl

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.collections.immutable.ImmutableList

/**
 * A configuration of actions  displayed at the top right corner of the screen.
 */
@Immutable
sealed class ToolbarAction {

    /**
     * Icon for this action.
     */
    abstract val icon: ImageVector

    /**
     * An action that executes [onClick] callback.
     */
    @Immutable
    data class Default(
        override val icon: ImageVector,
        val onClick: () -> Unit,
    ) : ToolbarAction()

    /**
     * An action that displays a context menu.
     */
    @Immutable
    data class ContextMenu(
        override val icon: ImageVector,
        val items: ImmutableList<ContextMenuItem>,
    ) : ToolbarAction()

}
