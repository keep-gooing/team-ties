package com.oleshchuk.teamties.data.calendar

import com.oleshchuk.teamties.data.CalendarDataRepository
import com.oleshchuk.teamties.data.calendar.entities.DataCalendar
import com.oleshchuk.teamties.data.calendar.exceptions.CalendarUnavailableDataException
import com.oleshchuk.teamties.data.calendar.remote.CalendarApi
import com.oleshchuk.teamties.data.calendar.remote.toDataCalendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class CalendarDataRepositoryImpl @Inject constructor(
    private val calendarApi: CalendarApi,
) : CalendarDataRepository {

    override suspend fun getCalendar(): DataCalendar {
        return try {
            calendarApi.getCalendar(user = "me").toDataCalendar()
        } catch (e: Exception) {
            throw CalendarUnavailableDataException(cause = e)
        }
    }

}
