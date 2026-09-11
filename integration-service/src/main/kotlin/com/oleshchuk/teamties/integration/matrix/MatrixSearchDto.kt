package com.oleshchuk.teamties.integration.matrix

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A message returned by a Matrix search. */
data class MatrixMessage(
    val roomId: String,
    val eventId: String,
    val sender: String,
    val body: String,
)

/** Request/response DTOs for the Matrix Client-Server search API. */

@Serializable
data class MatrixSearchRequest(
    @SerialName("search_categories") val searchCategories: SearchCategories,
)

@Serializable
data class SearchCategories(
    @SerialName("room_events") val roomEvents: RoomEventsCriteria,
)

@Serializable
data class RoomEventsCriteria(
    @SerialName("search_term") val searchTerm: String,
    @SerialName("order_by") val orderBy: String = "recent",
)

@Serializable
data class MatrixSearchResponse(
    @SerialName("search_categories") val searchCategories: ResultCategories = ResultCategories(),
)

@Serializable
data class ResultCategories(
    @SerialName("room_events") val roomEvents: RoomEventsResult = RoomEventsResult(),
)

@Serializable
data class RoomEventsResult(
    val results: List<RoomEventResultItem> = emptyList(),
)

@Serializable
data class RoomEventResultItem(
    val result: RoomEvent? = null,
)

@Serializable
data class RoomEvent(
    @SerialName("event_id") val eventId: String? = null,
    @SerialName("room_id") val roomId: String? = null,
    val sender: String? = null,
    val content: RoomEventContent? = null,
)

@Serializable
data class RoomEventContent(
    val body: String? = null,
)
