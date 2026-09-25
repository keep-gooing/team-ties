package com.oleshchuk.teamties.data.chats

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.oleshchuk.teamties.data.ChatAppearanceDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataChatAppearance
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ChatAppearanceDataRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ChatAppearanceDataRepository {

    override suspend fun getAppearance(roomId: String): DataChatAppearance? {
        val preferences = dataStore.data.first()
        val theme = preferences[themeKey(roomId)] ?: return null
        return DataChatAppearance(
            theme = theme,
            wallpaper = preferences[wallpaperKey(roomId)] ?: theme,
            bubbleColor = preferences[bubbleColorKey(roomId)] ?: theme,
        )
    }

    override suspend fun saveAppearance(roomId: String, appearance: DataChatAppearance) {
        dataStore.edit { preferences ->
            preferences[themeKey(roomId)] = appearance.theme
            preferences[wallpaperKey(roomId)] = appearance.wallpaper
            preferences[bubbleColorKey(roomId)] = appearance.bubbleColor
        }
    }

    private fun themeKey(roomId: String) = stringPreferencesKey("chat_theme_$roomId")

    private fun wallpaperKey(roomId: String) = stringPreferencesKey("chat_wallpaper_$roomId")

    private fun bubbleColorKey(roomId: String) = stringPreferencesKey("chat_bubble_color_$roomId")

}
