package com.oleshchuk.teamties.feature.tasks.domain.di

import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.usecases.ChangeTaskStatusUseCaseImpl
import com.oleshchuk.teamties.feature.tasks.domain.usecases.CreateTaskUseCaseImpl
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

    @Binds
    fun bindCreateTaskUseCase(
        impl: CreateTaskUseCaseImpl
    ): CreateTaskUseCase

    @Binds
    fun bindChangeTaskStatusUseCase(
        impl: ChangeTaskStatusUseCaseImpl
    ): ChangeTaskStatusUseCase

}
