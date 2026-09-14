package com.oleshchuk.teamties.feature.tasks.demo

import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DemoTasksModule {

    @Binds
    fun bindTasksRepository(impl: DemoTasksRepository): TasksRepository

}
