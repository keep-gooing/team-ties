package com.oleshchuk.teamties.glue.init

import com.oleshchuk.teamties.data.VersioningDataRepository
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.repositories.KeyFeaturesRepository
import com.oleshchuk.teamties.glue.init.mappers.KeyFeatureMapper
import java.time.Period
import java.time.ZonedDateTime
import javax.inject.Inject

internal class InitKeyFeaturesRepository @Inject constructor(
    private val versioningRepository: VersioningDataRepository,
    private val keyFeatureMapper: KeyFeatureMapper,
) : KeyFeaturesRepository {

    override suspend fun getKeyFeatures(): List<KeyFeature> {
        return versioningRepository.getKeyFeatures().map {
            keyFeatureMapper.toFeatureEntity(it)
        }
    }

    override suspend fun getDisplayPeriod(): Period {
        return versioningRepository.getDisplayPeriod()
    }

    override suspend fun saveDisplayTime(
        keyFeature: KeyFeature,
        time: ZonedDateTime
    ) {
        versioningRepository.saveLastDisplayTime(keyFeature.id, time)
    }

}
