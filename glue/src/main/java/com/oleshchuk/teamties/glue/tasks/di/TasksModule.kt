package com.oleshchuk.teamties.glue.tasks.di

import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import com.oleshchuk.teamties.feature.tasks.domain.resources.TasksStringProvider
import com.oleshchuk.teamties.glue.tasks.TasksRepositoryImpl
import com.oleshchuk.teamties.glue.tasks.TasksStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import dagger.multibindings.ClassKey
import com.oleshchuk.teamties.core.essentials.resources.StringProvider

@Module
@InstallIn(SingletonComponent::class)
internal interface TasksModule {

    @Binds
    fun bindTasksRepository(impl: TasksRepositoryImpl): TasksRepository

    @Binds
    @IntoMap
    @ClassKey(TasksStringProvider::class)
    fun bindTasksStringProvider(impl: TasksStringProviderImpl): StringProvider

}
