package com.oleshchuk.teamties.core.essentials.dialogs

/**
 * A common shared interface for launching dialogs and getting results.
 */
interface Dialogs {

    /**
     * Display an Alert Dialog configured by [DialogConfig]. The user choice
     * is returned as a boolean value, either confirmed (true), or dismissed (false).
     */
    suspend fun showAlertDialog(config: DialogConfig): Boolean

}
