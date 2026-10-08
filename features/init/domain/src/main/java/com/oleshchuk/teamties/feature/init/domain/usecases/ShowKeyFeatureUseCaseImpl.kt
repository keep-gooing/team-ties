package com.oleshchuk.teamties.feature.init.domain.usecases

import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import com.oleshchuk.teamties.feature.init.domain.ShowKeyFeatureUseCase
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.entities.ShowKeyFeatureResult
import com.oleshchuk.teamties.feature.init.domain.repositories.KeyFeaturesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

internal class ShowKeyFeatureUseCaseImpl @Inject constructor(
    private val keyFeaturesRepository: KeyFeaturesRepository,
    private val dateTimeProvider: DateTimeProvider,
) : ShowKeyFeatureUseCase {

    override fun invoke(): Flow<ShowKeyFeatureResult> = flow {
        if (shouldShowKeyFeature()) {
            val keyFeature = getKeyFeature()
            emit(ShowKeyFeatureResult.Show(keyFeature))
            saveDisplayTime(keyFeature)
        } else {
            emit(ShowKeyFeatureResult.Skip)
        }
    }

    private suspend fun shouldShowKeyFeature(): Boolean {
        val period = keyFeaturesRepository.getDisplayPeriod()
        val lastDisplayTime = keyFeaturesRepository.getKeyFeatures()
            .maxOf { it.lastDisplayTime }
        val now = dateTimeProvider.now()
        return lastDisplayTime + period < now
    }

    private suspend fun getKeyFeature(): KeyFeature {
        val keyFeatures = keyFeaturesRepository.getKeyFeatures()
        return keyFeatures.minBy { it.lastDisplayTime }
    }

    private suspend fun saveDisplayTime(keyFeature: KeyFeature) {
        val now = dateTimeProvider.now()
        keyFeaturesRepository.saveDisplayTime(keyFeature, now)
    }

}
