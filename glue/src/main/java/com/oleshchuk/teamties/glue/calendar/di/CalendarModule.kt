package com.oleshchuk.teamties.glue.calendar.di

import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import com.oleshchuk.teamties.glue.calendar.CalendarRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface CalendarModule {

    @Binds
    fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository

}
