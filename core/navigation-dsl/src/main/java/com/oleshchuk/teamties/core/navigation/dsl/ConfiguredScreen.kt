package com.oleshchuk.teamties.core.navigation.dsl

/**
 * Represents an already configured and ready-to-display screen.
 */
interface ConfiguredScreen {

    /**
     * The current toolbar to be rendered along with the screen content.
     */
    val toolbar: ScreenToolbar

    data object Empty : ConfiguredScreen {
        override val toolbar = ScreenToolbar.Hidden
    }

}
