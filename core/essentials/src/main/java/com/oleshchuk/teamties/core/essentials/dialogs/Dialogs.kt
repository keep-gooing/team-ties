package com.oleshchuk.teamties.core.essentials.dialogs

interface Dialogs {

    suspend fun showAlertDialog(config: DialogConfig): Boolean

}
