package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.feature.chats.presentation.ChatsViewModel.State
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class TestState(
    override val chats: ImmutableList<UiChat> = persistentListOf(),
) : State
