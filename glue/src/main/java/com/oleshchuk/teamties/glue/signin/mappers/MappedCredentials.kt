package com.oleshchuk.teamties.glue.signin.mappers

import com.oleshchuk.teamties.data.accounts.entities.AuthDataCredentials
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials

internal data class MappedCredentials(
    val origin: Credentials
) : AuthDataCredentials, Credentials by origin
