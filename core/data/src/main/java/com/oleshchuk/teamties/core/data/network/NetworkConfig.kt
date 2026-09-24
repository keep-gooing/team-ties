package com.oleshchuk.teamties.core.data.network

import com.oleshchuk.teamties.core.essentials.AppBuildConfigValues
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

data class NetworkConfig(
    val baseUrl: String,
    val integrationBaseUrl: String,
    override val isDebug: Boolean,
    val timeout: Duration = 10.seconds,
    val botUserId: String = "@collabbot:localhost",
) : AppBuildConfigValues
