@file:OptIn(ExperimentalMaterial3Api::class)

package com.oleshchuk.teamties.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.oleshchuk.teamties.navigation.base.ExtendedNavGraphBuilder
import com.oleshchuk.teamties.navigation.base.impl.ComposeDialogs
import com.oleshchuk.teamties.navigation.base.impl.ExtendedNavGraphBuilderImpl
import com.oleshchuk.teamties.navigation.base.impl.NavComponentAppRouter
import com.oleshchuk.teamties.navigation.base.effects.ProvideEffects

@Suppress("UNCHECKED_CAST")
@Composable
fun AppNavHost(
    modifier: Modifier,
    startDestination: Route = InitRoute,
    navGraphBuilder: ExtendedNavGraphBuilder.() -> Unit = {},
) {

    val backStack = rememberNavBackStack(startDestination)
        as NavBackStack<Route>

    val router = remember { NavComponentAppRouter(backStack) }
    val dialogs = remember { ComposeDialogs() }
    ProvideEffects(router, dialogs) {
        Surface(
            modifier = Modifier.background(MaterialTheme.colorScheme.background)
        ) {
            NavDisplay(
                backStack = backStack,
                modifier = modifier,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    ExtendedNavGraphBuilderImpl(
                        origin = this,
                        router = router,
                    ).apply {
                        buildAppNavGraph()
                        navGraphBuilder()
                    }
                },
                transitionSpec = {
                    ContentTransform(
                        targetContentEnter = fadeIn(tween(TransitionDurationMillis)),
                        initialContentExit = fadeOut(tween(TransitionDurationMillis))
                    )
                },
                popTransitionSpec = {
                    ContentTransform(
                        targetContentEnter = fadeIn(tween(TransitionDurationMillis)),
                        initialContentExit = fadeOut(tween(TransitionDurationMillis))
                    )
                }
            )
            dialogs.Renderer()
        }
    }
}

private const val TransitionDurationMillis = 700
