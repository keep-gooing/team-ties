package com.oleshchuk.teamties.navigation.base.effects

import com.oleshchuk.teamties.core.essentials.dialogs.DialogConfig
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.navigation.Route
import com.oleshchuk.teamties.navigation.base.AppRouter

internal class AppRouterProxy(
    private val host: EffectHost<AppRouter>,
) : AppRouter {
    override fun launch(route: Route) = host.execute { it.launch(route) }
    override fun restart(route: Route) = host.execute { it.restart(route) }
    override fun replace(route: Route) = host.execute { it.replace(route) }
    override fun goBack() = host.execute { it.goBack() }
}

internal class DialogsProxy(
    private val host: EffectHost<Dialogs>,
) : Dialogs {
    override suspend fun showAlertDialog(config: DialogConfig): Boolean = host.call { it.showAlertDialog(config) }
}
