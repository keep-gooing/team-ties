package com.oleshchuk.teamties.feature.init.domain

import com.oleshchuk.teamties.feature.init.domain.entities.ShowKeyFeatureResult
import kotlinx.coroutines.flow.Flow

interface ShowKeyFeatureUseCase {
    operator fun invoke(): Flow<ShowKeyFeatureResult>
}
