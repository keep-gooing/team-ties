package com.oleshchuk.teamties.glue.tasks.di

import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import com.oleshchuk.teamties.glue.tasks.TasksRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface TasksModule {

    @Binds
    fun bindTasksRepository(impl: TasksRepositoryImpl): TasksRepository

}
