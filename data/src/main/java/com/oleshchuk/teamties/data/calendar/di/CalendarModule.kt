package com.oleshchuk.teamties.data.calendar.di

import com.oleshchuk.teamties.data.CalendarDataRepository
import com.oleshchuk.teamties.data.calendar.CalendarDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface CalendarModule {

    @Binds
    fun bindCalendarDataRepository(impl: CalendarDataRepositoryImpl): CalendarDataRepository

}
