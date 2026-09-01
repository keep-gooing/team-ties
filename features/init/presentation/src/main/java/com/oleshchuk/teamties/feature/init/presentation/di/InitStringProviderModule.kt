package com.oleshchuk.teamties.feature.init.presentation.di

import com.oleshchuk.teamties.core.essentials.resources.StringProvider
import com.oleshchuk.teamties.feature.init.domain.resources.InitStringProvider
import com.oleshchuk.teamties.feature.init.presentation.resources.InitStringProviderImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap

@Module
@InstallIn(SingletonComponent::class)
interface InitStringProviderModule {

    @Binds
    @IntoMap
    @ClassKey(InitStringProvider::class)
    fun bindInitStringProviderIntoMap(
        impl: InitStringProviderImpl
    ): StringProvider

    @Binds
    fun bindInitStringProvider(
        impl: InitStringProviderImpl
    ): InitStringProvider

}
