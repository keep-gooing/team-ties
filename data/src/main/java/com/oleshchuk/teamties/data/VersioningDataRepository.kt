package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.versioning.entities.KeyFeatureDataEntity
import java.time.Period
import java.time.ZonedDateTime

/**
 * Repository for managing data associated with the current version of the app.
 * Currently it contains key app features of the current version + last display
 * time for each key feature.
 */
interface VersioningDataRepository {

    /**
     * Get the list of all app key features of the current app version.
     */
    suspend fun getKeyFeatures(): List<KeyFeatureDataEntity>

    /**
     * Get minimal period between displaying app key features to the user.
     */
    suspend fun getDisplayPeriod(): Period

    /**
     * Save display time of the specified key feature.
     */
    suspend fun saveLastDisplayTime(keyFeatureId: Id, time: ZonedDateTime)

    /**
     * Get the last display time of the specified key feature.
     */
    suspend fun getLastDisplayTime(keyFeatureId: Id): ZonedDateTime

}
