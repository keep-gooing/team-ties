package com.oleshchuk.teamties.data.versioning

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.data.R
import com.oleshchuk.teamties.data.VersioningDataRepository
import com.oleshchuk.teamties.data.versioning.entities.KeyFeatureDataEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

internal class VersioningDataRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>,
) : VersioningDataRepository {

    override suspend fun getKeyFeatures(): List<KeyFeatureDataEntity> = Id.idGenerator {
        listOf(
            KeyFeatureDataEntity(
                id = generateId(),
                title = context.getString(R.string.feature1_title),
                description = context.getString(R.string.feature1_description),
                image = ImageSource.Resource(R.drawable.feature1),
            ),
            KeyFeatureDataEntity(
                id = generateId(),
                title = context.getString(R.string.feature2_title),
                description = context.getString(R.string.feature2_description),
                image = ImageSource.Resource(R.drawable.feature2),
            ),
            KeyFeatureDataEntity(
                id = generateId(),
                title = context.getString(R.string.feature3_title),
                description = context.getString(R.string.feature3_description),
                image = ImageSource.Resource(R.drawable.feature3),
            ),
        )
    }

    override suspend fun getDisplayPeriod(): Period {
        return Period.ofDays(21)
    }

    override suspend fun saveLastDisplayTime(
        keyFeatureId: Id,
        time: ZonedDateTime
    ) {
        dataStore.edit { preferences ->
            preferences[key(keyFeatureId)] = DateTimeFormatter.ISO_ZONED_DATE_TIME.format(time)
        }
    }

    override suspend fun getLastDisplayTime(keyFeatureId: Id): ZonedDateTime {
        return dataStore.data
            .map { preferences ->
                preferences[key(keyFeatureId)]
                    ?.let {
                        ZonedDateTime.parse(preferences[key(keyFeatureId)])
                    }
                    ?: ZonedDateTime.of(LocalDateTime.MIN, ZoneOffset.UTC)
            }
            .first()
    }

    private fun key(id: Id): Preferences.Key<String> {
        return stringPreferencesKey("key-feature-display-time-$id")
    }

}
