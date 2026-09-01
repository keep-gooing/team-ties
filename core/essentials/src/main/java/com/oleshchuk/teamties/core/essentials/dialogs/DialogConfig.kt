package com.oleshchuk.teamties.core.essentials.dialogs

/**
 * Configuration of Alert Dialog that can be displayed by using [Dialogs.showAlertDialog].
 */
interface DialogConfig {

    /**
     * Title of the dialog.
     */
    val title: String

    /**
     * Text dialog content. Usually it is a question or important information.
     */
    val message: String

    /**
     * Text label of the positive action button (e.g. Ok, Confirm, etc.)
     */
    val positiveButton: String

    /**
     * Optional text label of the negative action button. The negative button
     * is optional, it will be hidden for `null` values or blank strings.
     */
    val negativeButton: String?

    /**
     * Default implementation of [DialogConfig].
     *
     * @see DialogConfig
     */
    data class Default(
        override val title: String,
        override val message: String,
        override val positiveButton: String,
        override val negativeButton: String? = null,
    ) : DialogConfig

}
