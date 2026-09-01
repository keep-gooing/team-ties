package com.oleshchuk.teamties.glue.init.mappers

import com.oleshchuk.teamties.data.VersioningDataRepository
import com.oleshchuk.teamties.data.versioning.entities.KeyFeatureDataEntity
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import javax.inject.Inject

internal interface KeyFeatureMapper {

    suspend fun toFeatureEntity(dataEntity: KeyFeatureDataEntity): KeyFeature

    class Default @Inject constructor(
        private val versioningRepository: VersioningDataRepository,
    ) : KeyFeatureMapper {
        override suspend fun toFeatureEntity(dataEntity: KeyFeatureDataEntity): KeyFeature {
            return KeyFeature(
                id = dataEntity.id,
                title = dataEntity.title,
                description = dataEntity.description,
                image = dataEntity.image,
                lastDisplayTime = versioningRepository.getLastDisplayTime(dataEntity.id),
            )
        }
    }

}
