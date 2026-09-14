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
        baseUrl = "http://10.0.2.2:8008/_matrix/client/v3/",
        // Integration service (Phase 1). 10.0.2.2 is the host machine as seen
        // from the Android emulator; the service listens on port 8080.
        integrationBaseUrl = "http://10.0.2.2:8080/",
        isDebug = BuildConfig.DEBUG,
    )

    @Provides
    fun provideAppBuildConfigValues(
        networkConfig: NetworkConfig
    ): AppBuildConfigValues = networkConfig

}
