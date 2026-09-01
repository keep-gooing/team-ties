package com.oleshchuk.teamties.navigation.base.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.EntryProviderScope
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.navigation.AppScreenScaffold
import com.oleshchuk.teamties.navigation.Route
import com.oleshchuk.teamties.navigation.base.ExtendedNavGraphBuilder
import kotlin.reflect.KClass

internal class ExtendedNavGraphBuilderImpl(
    private val router: NavComponentAppRouter,
    private val origin: EntryProviderScope<Route>
) : ExtendedNavGraphBuilder {

    override fun <T : Route> composable(
        routeClass: KClass<T>,
        configuration: ScreenScope.(T) -> Unit
    ) {
        origin.addEntryProvider(
            clazz = routeClass,
            content = { route ->
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()
                val viewModelStoreOwner = requireNotNull(LocalViewModelStoreOwner.current)
                viewModelStoreOwner as HasDefaultViewModelProviderFactory

                val nav3ScreenScope = remember(
                    context,
                    coroutineScope,
                    viewModelStoreOwner,
                    route,
                ) {
                    Nav3ScreenScope(context, coroutineScope, viewModelStoreOwner, viewModelStoreOwner).apply {
                        configuration(this, route)
                    }
                }

                AppScreenScaffold(
                    toolbar = nav3ScreenScope.toolbar,
                    onBackPressed = router::goBack,
                    showBackButton = !router.isRoot(route),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    nav3ScreenScope.Content()
                }
            }
        )
    }

}
