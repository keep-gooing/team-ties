package com.oleshchuk.teamties.navigation.base

import com.oleshchuk.teamties.navigation.Route

interface AppRouter {
    fun launch(route: Route)
    fun restart(route: Route)
    fun replace(route: Route)
    fun goBack()
}
