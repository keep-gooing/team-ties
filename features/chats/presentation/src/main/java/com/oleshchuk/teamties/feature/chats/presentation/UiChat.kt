package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.feature.chats.domain.entities.Chat

data class UiChat(
    val origin: Chat,
    val isEnabled: Boolean,
) : Chat by origin
