package com.oleshchuk.teamties.feature.tasks.domain.di

import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.usecases.GetMyTasksUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindGetMyTasksUseCase(
        impl: GetMyTasksUseCaseImpl
    ): GetMyTasksUseCase

}
