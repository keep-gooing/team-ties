package com.oleshchuk.teamties.feature.calendar.demo

import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DemoCalendarModule {

    @Binds
    fun bindCalendarRepository(impl: DemoCalendarRepository): CalendarRepository

}
