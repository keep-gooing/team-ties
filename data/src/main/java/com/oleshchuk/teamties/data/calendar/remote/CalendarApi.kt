package com.oleshchuk.teamties.data.calendar.remote

import com.oleshchuk.teamties.data.calendar.remote.dto.CalendarResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

internal interface CalendarApi {

    @GET("api/calendar")
    suspend fun getCalendar(
        @Query("user") user: String = "me",
    ): CalendarResponseDto

}
