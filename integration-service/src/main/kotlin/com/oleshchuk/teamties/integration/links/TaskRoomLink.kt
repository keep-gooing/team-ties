package com.oleshchuk.teamties.integration.links

import kotlinx.serialization.Serializable

/**
 * Association between a Jira issue and the Matrix room it was created from,
 * plus the last status seen by the poller (used to detect changes).
 */
@Serializable
data class TaskRoomLink(
    val taskKey: String,
    val roomId: String,
    val lastStatus: String,
)
