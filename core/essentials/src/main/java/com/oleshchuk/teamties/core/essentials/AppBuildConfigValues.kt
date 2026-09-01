package com.oleshchuk.teamties.core.essentials

import java.util.Optional
import javax.inject.Inject
import kotlin.jvm.optionals.getOrNull

interface AppBuildConfigValues {
    val isDebug: Boolean
}

class AppBuildConfig @Inject constructor(
    private val appBuildConfigValues: Optional<AppBuildConfigValues>
) : AppBuildConfigValues {
    override val isDebug: Boolean get() = appBuildConfigValues.getOrNull()?.isDebug ?: true
}
