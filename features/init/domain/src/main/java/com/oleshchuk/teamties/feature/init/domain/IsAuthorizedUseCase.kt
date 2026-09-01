package com.oleshchuk.teamties.feature.init.domain

interface IsAuthorizedUseCase {
    suspend operator fun invoke(): Boolean
}
