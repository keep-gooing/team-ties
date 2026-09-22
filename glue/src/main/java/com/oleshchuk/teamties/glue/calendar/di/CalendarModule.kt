package com.oleshchuk.teamties.glue.calendar.di

import com.oleshchuk.teamties.feature.calendar.domain.repositories.CalendarRepository
import com.oleshchuk.teamties.feature.calendar.domain.resources.CalendarStringProvider
import com.oleshchuk.teamties.glue.calendar.CalendarRepositoryImpl
import com.oleshchuk.teamties.glue.calendar.CalendarStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import dagger.multibindings.ClassKey
import com.oleshchuk.teamties.core.essentials.resources.StringProvider

@Module
@InstallIn(SingletonComponent::class)
internal interface CalendarModule {

    @Binds
    fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository

    @Binds
    @IntoMap
    @ClassKey(CalendarStringProvider::class)
    fun bindCalendarStringProvider(impl: CalendarStringProviderImpl): StringProvider

}
