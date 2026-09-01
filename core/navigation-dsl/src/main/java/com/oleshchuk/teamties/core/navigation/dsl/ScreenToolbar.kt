package com.oleshchuk.teamties.core.navigation.dsl

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * A screen toolbar configuration.
 */
@Immutable
sealed class ScreenToolbar {

    /**
     * No toolbar. A screen will be displayed without top-level app bar.
     */
    @Immutable
    data object Hidden : ScreenToolbar()

    /**
     * A default toolbar with title and optional additional actions.
     */
    @Immutable
    data class Default(
        val title: String,
        val actions: ImmutableList<ToolbarAction> = persistentListOf(),
    ) : ScreenToolbar()

}
