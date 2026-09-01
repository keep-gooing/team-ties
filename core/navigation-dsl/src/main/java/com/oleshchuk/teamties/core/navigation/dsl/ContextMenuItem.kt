package com.oleshchuk.teamties.core.navigation.dsl

import androidx.compose.runtime.Immutable

/**
 * Represents a single context menu item.
 */
@Immutable
data class ContextMenuItem(

    /**
     * A title of this context menu item.
     */
    val title: String,

    /**
     * A callback to be executed on click on this item.
     */
    val onClick: () -> Unit,

)
