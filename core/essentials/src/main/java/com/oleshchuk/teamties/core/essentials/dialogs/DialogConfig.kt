package com.oleshchuk.teamties.core.essentials.dialogs

interface DialogConfig {

    val title: String

    val message: String

    val positiveButton: String

    val negativeButton: String?

    data class Default(
        override val title: String,
        override val message: String,
        override val positiveButton: String,
        override val negativeButton: String? = null,
    ) : DialogConfig

}
