package com.oleshchuk.teamties.di

import com.oleshchuk.teamties.BuildConfig
import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.core.essentials.AppBuildConfigValues
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule {

    @Provides
    @Singleton
    fun provideNetworkConfig() = NetworkConfig(
        baseUrl = BuildConfig.MATRIX_BASE_URL,
        integrationBaseUrl = BuildConfig.INTEGRATION_BASE_URL,
        botUserId = BuildConfig.BOT_USER_ID,
        isDebug = BuildConfig.DEBUG,
    )

    @Provides
    fun provideAppBuildConfigValues(
        networkConfig: NetworkConfig
    ): AppBuildConfigValues = networkConfig

}
