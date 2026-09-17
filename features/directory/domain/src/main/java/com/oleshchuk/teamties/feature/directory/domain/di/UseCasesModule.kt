package com.oleshchuk.teamties.feature.directory.domain.di

import com.oleshchuk.teamties.feature.directory.domain.GetDirectoryUseCase
import com.oleshchuk.teamties.feature.directory.domain.GetEmployeeUseCase
import com.oleshchuk.teamties.feature.directory.domain.usecases.GetDirectoryUseCaseImpl
import com.oleshchuk.teamties.feature.directory.domain.usecases.GetEmployeeUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindGetDirectoryUseCase(impl: GetDirectoryUseCaseImpl): GetDirectoryUseCase

    @Binds
    fun bindGetEmployeeUseCase(impl: GetEmployeeUseCaseImpl): GetEmployeeUseCase

}
