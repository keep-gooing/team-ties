package com.oleshchuk.teamties.core.data.datastore

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

/**
 * Main data store of the application.
 */
internal val Context.appDataStore by preferencesDataStore(
    name = "app-data-store"
)
