package com.oleshchuk.teamties.core.navigation.dsl.toolbar.internal

import android.content.Context
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.ActionScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.ContextMenuActionScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.ToolbarScope
import kotlinx.collections.immutable.toImmutableList

internal class ToolbarScopeImpl(
    private val context: Context
) : ToolbarScope {

    override var title: String = "Title"
    override var titleRes: Int = 0
        set(value) {
            field = value
            title = context.getString(value)
        }

    internal val actions = mutableListOf<ToolbarAction>()

    override fun action(block: ActionScope.() -> Unit) {
        val actionScope = ActionScopeImpl()
        actionScope.apply(block)
        actions.add(
            ToolbarAction.Default(
                icon = actionScope.icon,
                onClick = actionScope.onClick,
            )
        )
    }

    override fun contextMenuAction(block: ContextMenuActionScope.() -> Unit) {
        val contextMenuActionScope = ContextMenuActionScopeImpl(context)
        contextMenuActionScope.apply(block)
        actions.add(
            ToolbarAction.ContextMenu(
                icon = contextMenuActionScope.icon,
                items = contextMenuActionScope.menuItems.toImmutableList()
            )
        )
    }
}
