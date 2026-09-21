package com.oleshchuk.teamties.feature.calendar.domain.di

import com.oleshchuk.teamties.feature.calendar.domain.GetCalendarUseCase
import com.oleshchuk.teamties.feature.calendar.domain.usecases.GetCalendarUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindGetCalendarUseCase(impl: GetCalendarUseCaseImpl): GetCalendarUseCase

}
