package com.oleshchuk.teamties.glue.signup.mappers

import com.oleshchuk.teamties.data.accounts.entities.NewDataAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount

internal data class MappedNewAccount(
    val origin: NewAccount,
) : NewAccount by origin, NewDataAccount
