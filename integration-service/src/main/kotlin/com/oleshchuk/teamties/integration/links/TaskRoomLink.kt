package com.oleshchuk.teamties.integration.links

import kotlinx.serialization.Serializable

@Serializable
data class TaskRoomLink(
    val taskKey: String,
    val roomId: String,
    val lastStatus: String,
    val lastChangelogId: Long? = null,
)
