package com.oleshchuk.teamties.core.common.android.di

import com.oleshchuk.teamties.core.essentials.AppBuildConfigValues
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface AppBuildConfigModule {

    @BindsOptionalOf
    fun bindAppBuildConfigValues(): AppBuildConfigValues

}
