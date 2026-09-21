package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.calendar.entities.DataCalendar

interface CalendarDataRepository {

    suspend fun getCalendar(): DataCalendar

}
