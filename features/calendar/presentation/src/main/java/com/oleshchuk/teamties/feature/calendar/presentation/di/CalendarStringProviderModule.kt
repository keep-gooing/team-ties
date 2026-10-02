package com.oleshchuk.teamties.feature.calendar.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.calendar.presentation.resources.CalendarExceptionLocalizer
import com.oleshchuk.teamties.feature.calendar.presentation.resources.CalendarStringProvider
import com.oleshchuk.teamties.feature.calendar.presentation.resources.CalendarStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface CalendarStringProviderModule {

    @Binds
    fun bindCalendarStringProvider(
        impl: CalendarStringProviderImpl
    ): CalendarStringProvider

    @Binds
    @IntoSet
    fun bindCalendarExceptionLocalizer(
        impl: CalendarExceptionLocalizer
    ): ExceptionLocalizer

}
