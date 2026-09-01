package com.oleshchuk.teamties.data.accounts.di

import com.oleshchuk.teamties.data.AccountsDataRepository
import com.oleshchuk.teamties.data.accounts.AccountsDataRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface AccountsModule {

    @Binds
    fun bindAccountsDataRepository(impl: AccountsDataRepositoryImpl): AccountsDataRepository

}
