package com.oleshchuk.teamties.feature.chats.presentation.conversation

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId

class ConversationControlsTest : AbstractComposableTest() {

    @Test
    fun `GIVEN composer WHEN text typed and sent THEN callback gets text and field clears`() = runTest {
        val sent = mutableListOf<String>()
        setContent {
            MessageComposer(accent = Color.Blue, onSend = { sent += it }, onPickImage = {}, onPickFile = {})
        }

        onNodeWithText("Message").assertIsDisplayed()
        onNodeWithContentDescription("Send").assertIsNotEnabled()
        onNode(hasSetTextAction()).performTextInput("Hi team")
        onNodeWithContentDescription("Send").assertIsEnabled().performClick()

        assertEquals(listOf("Hi team"), sent)
        onNodeWithText("Message").assertIsDisplayed()
    }

    @Test
    fun `GIVEN composer WHEN attachment options chosen THEN pickers are requested`() = runTest {
        var images = 0
        var files = 0
        setContent {
            MessageComposer(accent = Color.Blue, onSend = {}, onPickImage = { images++ }, onPickFile = { files++ })
        }

        onNodeWithContentDescription("Attach").performClick()
        onNodeWithText("Photo").performClick()
        onNodeWithContentDescription("Attach").performClick()
        onNodeWithText("File").performClick()

        assertEquals(1, images)
        assertEquals(1, files)
    }

    @Test
    fun `GIVEN appearance sheet WHEN theme wallpaper and color chosen THEN changes are reported`() = runTest {
        val changes = mutableListOf<ChatAppearance>()
        setContent {
            ChatAppearanceSheet(
                appearance = ChatAppearance.Default,
                onAppearanceChange = { changes += it },
                onDismiss = {},
            )
        }

        onNodeWithText("Chat appearance").assertIsDisplayed()
        onAllNodes(hasClickAction() and hasAnySibling(hasText("Ocean")))[1].performClick()
        onAllNodes(hasClickAction() and hasAnySibling(hasText("Waves")))[1].performClick()
        onNodeWithContentDescription("Indigo").assertIsDisplayed()

        assertEquals(
            ChatAppearance(themeKey = "ocean", wallpaperKey = "ocean", bubbleColorKey = "sky"),
            changes[0],
        )
        assertEquals(ChatAppearance.Default.copy(wallpaperKey = "ocean"), changes[1])
    }

    @Test
    fun `GIVEN appearance sheet WHEN bubble color chosen THEN change is reported`() = runTest {
        val changes = mutableListOf<ChatAppearance>()
        val appearance = ChatAppearance(themeKey = "custom", wallpaperKey = "plain", bubbleColorKey = "teal")
        setContent {
            ChatAppearanceSheet(appearance = appearance, onAppearanceChange = { changes += it }, onDismiss = {})
        }

        onNode(
            SemanticsMatcher("click label Indigo") {
                it.config.getOrNull(SemanticsActions.OnClick)?.label == "Indigo"
            }
        ).performClick()

        assertEquals(appearance.copy(bubbleColorKey = "indigo"), changes.single())
    }

    @Test
    @Config(qualifiers = "+night")
    fun `GIVEN dark theme WHEN appearance sheet shown THEN dark previews render`() = runTest {
        setContent {
            ChatAppearanceSheet(appearance = ChatAppearance.Default, onAppearanceChange = {}, onDismiss = {})
        }

        onNodeWithText("Chat appearance").assertIsDisplayed()
    }

    @Test
    fun `GIVEN every wallpaper WHEN drawn in light and dark THEN all patterns render`() = runTest {
        setContent {
            Column {
                ChatPalette.wallpapers.forEach { wallpaper ->
                    listOf(wallpaper.light, wallpaper.dark).forEach { style ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .chatWallpaper(style)
                        )
                    }
                }
            }
        }

        drawWindow()
        assertEquals(WallpaperPattern.entries.toSet(), ChatPalette.wallpapers.map { it.light.pattern }.toSet())
    }

    private fun ComposeTestScope.drawWindow() {
        val view = (context as Activity).window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
    }

    @Test
    fun `GIVEN palette WHEN unknown keys requested THEN falls back to first entries`() {
        assertEquals(ChatPalette.wallpapers.first(), ChatPalette.wallpaper("missing"))
        assertEquals(ChatPalette.bubbleColors.first(), ChatPalette.bubbleColor("missing"))
        val theme = ChatPalette.themes.last()
        assertEquals(
            ChatAppearance(theme.key, theme.wallpaperKey, theme.bubbleColorKey),
            ChatPalette.appearanceOf(theme),
        )
        val dark = ChatPalette.colors(ChatPalette.wallpaper("classic"), ChatPalette.bubbleColor("amber"), darkTheme = true)
        val light = ChatPalette.colors(ChatPalette.wallpaper("classic"), ChatPalette.bubbleColor("amber"), darkTheme = false)
        assertTrue(dark.wallpaper.isDark)
        assertEquals(Color.White, light.incoming)
        assertTrue(dark.accent.red >= light.accent.red)
    }

    @Test
    fun `GIVEN formatter WHEN formatting times and days THEN uses relative labels`() = runTest {
        lateinit var formatter: MessageTimeFormatter
        setContent { formatter = rememberMessageTimeFormatter() }

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val noon = today.atTime(12, 5).atZone(zone).toInstant().toEpochMilli()

        assertEquals("", formatter.clock(0))
        assertTrue(formatter.clock(noon).isNotBlank())
        assertEquals(today, formatter.day(noon))
        assertEquals("Today", formatter.dayLabel(today))
        assertEquals("Yesterday", formatter.dayLabel(today.minusDays(1)))
        assertTrue(formatter.dayLabel(today.minusYears(2)).endsWith(today.minusYears(2).year.toString()))
        val sameYear = if (today.dayOfYear > 3) today.withDayOfYear(1) else today.plusDays(2)
        assertTrue(formatter.dayLabel(sameYear).isNotBlank())
        val twelveHour = MessageTimeFormatter(context, is24Hour = false, locale = java.util.Locale.US)
        assertTrue(twelveHour.clock(noon).endsWith("PM"))
    }

}
