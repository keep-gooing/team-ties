package com.oleshchuk.teamties.core.theme.components

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.theme.R
import com.oleshchuk.teamties.core.theme.material.MessengerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ThemeComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var activity: Activity? = null

    private fun drawWindow() {
        val view = activity!!.window.decorView
        view.draw(Canvas(Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)))
    }

    @Test
    fun `GIVEN generated and photo avatars WHEN drawn THEN every portrait renders`() {
        val names = listOf("Alice", "@bob:localhost", "Ольга", "Zed Unknown", "Mia", "Noah", "Liam", "Emma", "Ava", "Leo", "Ivy", "Max")
        composeRule.setContent {
            activity = LocalContext.current as Activity
            MessengerTheme {
                Column {
                    names.forEach { name ->
                        AvatarImageView(name = name, imageSource = ImageSource.Empty, modifier = Modifier.size(40.dp))
                    }
                    AvatarImageView(name = "Remote", imageSource = ImageSource.Remote("https://example.invalid/a.png"), modifier = Modifier.size(40.dp))
                    AvatarImageView(name = "Local", imageSource = ImageSource.Resource(R.drawable.ic_empty_image), modifier = Modifier.size(40.dp))
                }
            }
        }

        composeRule.onNodeWithContentDescription("Avatar of Alice").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Avatar of Local").assertExists()
        drawWindow()
    }

    @Test
    fun `GIVEN image sources WHEN shown THEN each kind renders`() {
        composeRule.setContent {
            activity = LocalContext.current as Activity
            MessengerTheme {
                Column {
                    ImageView(ImageSource.Empty, Modifier.size(40.dp), "empty")
                    ImageView(ImageSource.Resource(R.drawable.ic_empty_image), Modifier.size(40.dp), "local")
                    ImageView(ImageSource.Remote("https://example.invalid/b.png"), Modifier.size(40.dp), "remote")
                    AutoScaledText(text = "AB", color = Color.Red, modifier = Modifier.size(40.dp))
                }
            }
        }

        composeRule.onNodeWithContentDescription("empty").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("local").assertIsDisplayed()
        drawWindow()
    }

    @Test
    fun `GIVEN splash WHEN animated and static THEN brand texts are shown`() {
        composeRule.setContent {
            activity = LocalContext.current as Activity
            MessengerTheme {
                Column {
                    BrandSplashView(Modifier.size(200.dp), animate = true)
                    BrandSplashView(Modifier.size(200.dp), animate = false)
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.onAllNodesWithText("Your team, always connected", useUnmergedTree = true).assertCountEquals(2)
        drawWindow()
    }

}
