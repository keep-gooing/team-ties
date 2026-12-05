package com.oleshchuk.teamties.core.presentation.test

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.ViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.theme.material.MessengerTheme
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [ 36 ],
    qualifiers = RobolectricDeviceQualifiers.Pixel6,
)
abstract class AbstractComposableTest {

    @get:Rule val composeRule = createComposeRule()

    protected fun runTest(
        block: ComposeTestScope.() -> Unit,
    ) {
        ComposeTestScopeImpl(composeRule).apply(block)
    }

    interface ComposeTestScope : SemanticsNodeInteractionsProvider {

        val context: Context

        fun setContent(
            autoAdvance: Boolean = true,
            content: @Composable () -> Unit,
        )

        fun takeScreenshot()

        fun setScreen(
            vararg viewModels: ViewModel,
            screen: ScreenScope.() -> Unit,
        ): TestScreenScope

        fun advanceTimeBy(millis: Long)
    }

    private class ComposeTestScopeImpl(
        private val rule: ComposeContentTestRule,
    ) : ComposeTestScope, SemanticsNodeInteractionsProvider by rule {

        @Suppress("UNCHECKED_CAST")
        override val context: Context
            get() = (rule as AndroidComposeTestRule<*, ComponentActivity>).activity

        override fun setContent(
            autoAdvance: Boolean,
            content: @Composable (() -> Unit),
        ) {
            rule.mainClock.autoAdvance = autoAdvance
            rule.setContent {
                MessengerTheme(content = content)
            }
        }

        override fun setScreen(
            vararg viewModels: ViewModel,
            screen: ScreenScope.() -> Unit,
        ): TestScreenScope {
            val scope = TestScreenScope(context, viewModels.toList())
            scope.screen()
            setContent(content = { scope.Content() })
            return scope
        }

        override fun takeScreenshot() {
            rule.onRoot().captureRoboImage()
        }

        override fun advanceTimeBy(millis: Long) {
            if (rule.mainClock.autoAdvance) {
                fail("advanceTimeBy() can be called only after setContent(autoAdvance = false) { ... }.")
            }
            rule.mainClock.advanceTimeBy(millis)
        }
    }

}
