package com.oleshchuk.teamties.core.essentials.exceptions.base

import com.oleshchuk.teamties.core.essentials.resources.StringProviderStore

interface WithLocalizedMessage {

    fun getLocalizedErrorMessage(stringProviderStore: StringProviderStore): String

}
