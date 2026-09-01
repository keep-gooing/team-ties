package com.oleshchuk.teamties.navigation.base.effects

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.navigation.base.AppRouter
import dagger.hilt.android.EntryPointAccessors

@Composable
internal fun ProvideEffects(
    router: AppRouter,
    dialogs: Dialogs,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val hosts = remember(context) {
        EntryPointAccessors.fromActivity(context.findActivity(), EffectHostsEntryPoint::class.java)
    }
    DisposableEffect(hosts, router) {
        val host = hosts.appRouterHost()
        host.attach(router)
        onDispose { host.detach(router) }
    }
    DisposableEffect(hosts, dialogs) {
        val host = hosts.dialogsHost()
        host.attach(dialogs)
        onDispose { host.detach(dialogs) }
    }
    content()
}

private tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("Activity is not found")
}
