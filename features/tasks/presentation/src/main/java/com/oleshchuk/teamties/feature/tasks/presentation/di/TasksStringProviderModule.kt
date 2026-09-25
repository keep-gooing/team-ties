package com.oleshchuk.teamties.feature.tasks.presentation.di

import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.feature.tasks.presentation.resources.TasksExceptionLocalizer
import com.oleshchuk.teamties.feature.tasks.presentation.resources.TasksStringProvider
import com.oleshchuk.teamties.feature.tasks.presentation.resources.TasksStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal interface TasksStringProviderModule {

    @Binds
    fun bindTasksStringProvider(
        impl: TasksStringProviderImpl
    ): TasksStringProvider

    @Binds
    @IntoSet
    fun bindTasksExceptionLocalizer(
        impl: TasksExceptionLocalizer
    ): ExceptionLocalizer

}
