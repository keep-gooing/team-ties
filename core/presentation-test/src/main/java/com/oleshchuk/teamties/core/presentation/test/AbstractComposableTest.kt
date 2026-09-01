package com.oleshchuk.teamties.core.presentation.test

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.oleshchuk.teamties.core.theme.material.MessengerTheme
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A base abstract class for simplifying writing unit tests
 * and screenshot tests for Composable functions.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [ 36 ],
    qualifiers = RobolectricDeviceQualifiers.Pixel6,
)
abstract class AbstractComposableTest {

    @get:Rule val composeRule = createComposeRule()

    /**
     * Begin test of any composable function.
     *
     * Usage example:
     *
     * ```
     * runTest {
     *     // setup dependencies:
     *     val state = State(...)
     *
     *     setContent {
     *         // composable content
     *         MyContent(state)
     *     }
     *
     *     takeScreenshot()
     * }
     * ```
     */
    protected fun runTest(
        block: ComposeTestScope.() -> Unit,
    ) {
        ComposeTestScopeImpl(composeRule).apply(block)
    }

    interface ComposeTestScope : SemanticsNodeInteractionsProvider {

        /**
         * Get the current activity context.
         */
        val context: Context

        /**
         * Set any composable function to be tested.
         */
        fun setContent(
            autoAdvance: Boolean = true,
            content: @Composable () -> Unit,
        )

        fun takeScreenshot()

        /**
         * Advance virtual test time by [millis] ms. Works only
         * with disabled `autoAdvance = false` argument assigned via [setContent].
         */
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
