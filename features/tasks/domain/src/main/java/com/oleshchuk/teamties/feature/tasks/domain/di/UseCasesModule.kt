package com.oleshchuk.teamties.feature.tasks.domain.di

import com.oleshchuk.teamties.feature.tasks.domain.AddTaskCommentUseCase
import com.oleshchuk.teamties.feature.tasks.domain.ChangeTaskStatusUseCase
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetMyTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.GetTaskDetailsUseCase
import com.oleshchuk.teamties.feature.tasks.domain.usecases.AddTaskCommentUseCaseImpl
import com.oleshchuk.teamties.feature.tasks.domain.usecases.ChangeTaskStatusUseCaseImpl
import com.oleshchuk.teamties.feature.tasks.domain.usecases.CreateTaskUseCaseImpl
import com.oleshchuk.teamties.feature.tasks.domain.usecases.FindSimilarTasksUseCaseImpl
import com.oleshchuk.teamties.feature.tasks.domain.usecases.GetMyTasksUseCaseImpl
import com.oleshchuk.teamties.feature.tasks.domain.usecases.GetTaskDetailsUseCaseImpl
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

    @Binds
    fun bindGetTaskDetailsUseCase(
        impl: GetTaskDetailsUseCaseImpl
    ): GetTaskDetailsUseCase

    @Binds
    fun bindAddTaskCommentUseCase(
        impl: AddTaskCommentUseCaseImpl
    ): AddTaskCommentUseCase

    @Binds
    fun bindFindSimilarTasksUseCase(
        impl: FindSimilarTasksUseCaseImpl
    ): FindSimilarTasksUseCase

}
