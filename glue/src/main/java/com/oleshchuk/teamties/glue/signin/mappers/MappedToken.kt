package com.oleshchuk.teamties.glue.signin.mappers

import com.oleshchuk.teamties.data.session.entities.AuthDataToken
import com.oleshchuk.teamties.feature.signin.domain.entities.Token

internal data class MappedToken(
    val origin: AuthDataToken.Default
) : Token
