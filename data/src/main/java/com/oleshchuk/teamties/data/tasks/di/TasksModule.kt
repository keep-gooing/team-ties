package com.oleshchuk.teamties.data.tasks.di

import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.data.tasks.TasksDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface TasksModule {

    @Binds
    fun bindTasksDataRepository(impl: TasksDataRepositoryImpl): TasksDataRepository

}
