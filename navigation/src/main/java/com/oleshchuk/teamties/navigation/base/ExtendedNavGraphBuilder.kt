package com.oleshchuk.teamties.navigation.base

import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.navigation.Route
import kotlin.reflect.KClass

interface ExtendedNavGraphBuilder {

    fun <T : Route> composable(
        routeClass: KClass<T>,
        configuration: ScreenScope.(T) -> Unit,
    )

}

inline fun <reified T : Route> ExtendedNavGraphBuilder.composable(
    noinline configuration: ScreenScope.(T) -> Unit,
) = composable(T::class, configuration)
