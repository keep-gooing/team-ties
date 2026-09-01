package com.oleshchuk.teamties.core.navigation.dsl

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

/**
 * A base configuration for all screens. You can define a new screen within
 * any feature module by creating a top-level extension function on this interface.
 *
 * For example:
 *
 * ```
 * fun ScreenScope.myScreen(args: String) {
 *     toolbar {
 *         title = "Screen Title"
 *     }
 *     content {
 *         Text("Hello World")
 *     }
 * }
 * ```
 */
interface ScreenScope : ConfiguredScreen {

    /**
     * A context instance that can be accessible in your screens.
     */
    val context: Context

    /**
     * A coroutine scope accessible in your screens. The lifecycle
     * of this scope matches the screen lifecycle.
     */
    val coroutineScope: CoroutineScope

    /**
     * Get an instance of any hilt view-model for your screen.
     */
    fun <T : ViewModel> viewModel(vmClass: KClass<T>): T

    /**
     * Get an instance of any assisted injected view-model for your screen.
     */
    fun <T : ViewModel, F> viewModel(
        vmClass: KClass<T>,
        callback: F.() -> T,
    ): T

    /**
     * Set an optional toolbar for this screen. Also, you can use a more
     * convenient `toolbar { ... }` extension.
     */
    override var toolbar: ScreenToolbar

    /**
     * Set a screen content.
     */
    fun content(block: @Composable () -> Unit)
}

/**
 * Get an instance of any hilt view-model for your screen.
 */
inline fun <reified T : ViewModel> ScreenScope.viewModel(): T {
    return viewModel(T::class)
}
