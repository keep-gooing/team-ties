package com.oleshchuk.teamties.feature.chats.domain.entities

data class ChatAppearance(
    val themeKey: String,
    val wallpaperKey: String,
    val bubbleColorKey: String,
) {

    companion object {
        const val DEFAULT_THEME = "classic"
        const val DEFAULT_WALLPAPER = "classic"
        const val DEFAULT_BUBBLE_COLOR = "indigo"

        val Default = ChatAppearance(
            themeKey = DEFAULT_THEME,
            wallpaperKey = DEFAULT_WALLPAPER,
            bubbleColorKey = DEFAULT_BUBBLE_COLOR,
        )
    }

}
