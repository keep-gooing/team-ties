package com.oleshchuk.teamties.core.navigation.dsl.toolbar

import androidx.compose.ui.graphics.vector.ImageVector
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.internal.ToolbarScopeImpl
import kotlinx.collections.immutable.toImmutableList

/**
 * Define a toolbar for the screen.
 *
 * Usage example:
 *
 * ```
 * fun ScreenScope.myScreen() {
 *     toolbar {
 *         titleRes = R.string.myScreenTitle
 *     }
 *     content {
 *         // screen content here
 *     }
 * }
 * ```
 */
fun ScreenScope.toolbar(
    block: ToolbarScope.() -> Unit
) {
    val toolbarScope = ToolbarScopeImpl(context)
    toolbarScope.apply(block)
    toolbar = ScreenToolbar.Default(
        title = toolbarScope.title,
        actions = toolbarScope.actions.toImmutableList()
    )
}

/**
 * A screen toolbar configuration that is accessible within `toolbar { ... }` configuration.
 */
interface ToolbarScope {

    /**
     * Set/update a screen title.
     */
    var title: String

    /**
     * Set/update a screen title by a value from android string resources.
     */
    var titleRes: Int

    /**
     * Add an action to the toolbar. Actions are displayed at the top right corner
     * of the screen.
     *
     * ```
     * action {
     *     icon = Icons.Default.Add
     *     onClick = { /* do something */ }
     * }
     * ```
     */
    fun action(block: ActionScope.() -> Unit)

    /**
     * Add an action to the toolbar that opens a context menu defined by [block]
     * configuration.
     *
     * ```
     * contextMenuAction {
     *     icon = Icons.Default.Add
     *     item {
     *         title = "Menu Item"
     *         onClick = { /* action here*/ }
     *     }
     * }
     * ```
     *
     * @see ContextMenuActionScope
     */
    fun contextMenuAction(block: ContextMenuActionScope.() -> Unit)

}

/**
 * A configuration for actions displayed in a screen toolbar.
 */
interface ActionScope {

    /**
     * Icon for this action.
     */
    var icon: ImageVector

    /**
     * OnClick callback to be executed by this action.
     */
    var onClick: () -> Unit

}

/**
 * A configuration for actions displayed in a screen toolbar that
 * launch a context menu on click event.
 */
interface ContextMenuActionScope {

    /**
     * Icon for this action.
     */
    var icon: ImageVector

    /**
     * Context menu configuration for this action to be displayed on click.
     */
    fun item(block: ContextMenuItemScope.() -> Unit)
}

/**
 * A configuration for a context menu item.
 */
interface ContextMenuItemScope {

    /**
     * A text label for this item.
     */
    var title: String

    /**
     * A text label for this item loaded from android string resources.
     */
    var titleRes: Int

    /**
     * Action to be executed on click on this context menu item.
     */
    var onClick: () -> Unit

}
