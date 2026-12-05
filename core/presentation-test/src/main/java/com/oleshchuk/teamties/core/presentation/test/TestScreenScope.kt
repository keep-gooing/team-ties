package com.oleshchuk.teamties.core.presentation.test

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import com.oleshchuk.teamties.core.essentials.exceptions.handler.ExceptionHandler
import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import com.oleshchuk.teamties.core.presentation.WithCommonDependencies
import com.oleshchuk.teamties.core.presentation.WithInitCallback
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlin.reflect.KClass

class TestScreenScope(
    override val context: Context,
    viewModels: List<ViewModel>,
    override val coroutineScope: CoroutineScope = MainScope(),
) : ScreenScope {

    private val viewModels = viewModels.onEach { viewModel ->
        val logger = mockk<Logger>(relaxed = true)
        (viewModel as? WithCommonDependencies)?.initDependencies(logger, mockk<ExceptionHandler>(relaxed = true))
        (viewModel as? WithInitCallback)?.initializeViewModel(logger)
    }

    private var block: (@Composable () -> Unit)? = null

    override var toolbar: ScreenToolbar = ScreenToolbar.Hidden

    val title: String?
        get() = (toolbar as? ScreenToolbar.Default)?.title

    val actions: List<ToolbarAction>
        get() = (toolbar as? ScreenToolbar.Default)?.actions.orEmpty()

    override fun <T : ViewModel> viewModel(vmClass: KClass<T>): T {
        return viewModels.filterIsInstance(vmClass.java).first()
    }

    override fun <T : ViewModel, F> viewModel(vmClass: KClass<T>, callback: F.() -> T): T {
        return viewModel(vmClass)
    }

    override fun content(block: @Composable () -> Unit) {
        this.block = block
    }

    fun clickAction(index: Int = 0) {
        (actions[index] as ToolbarAction.Default).onClick()
    }

    @Composable
    fun Content() {
        block?.invoke()
    }

}
