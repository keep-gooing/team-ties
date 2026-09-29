package com.oleshchuk.teamties.feature.chats.presentation.conversation

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.presentation.R
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class WallpaperPattern {
    None,
    Dots,
    Waves,
    Bubbles,
    Diagonal,
    Stars,
}

@Immutable
data class WallpaperStyle(
    val colors: List<Color>,
    val pattern: WallpaperPattern,
    val patternColor: Color,
    val isDark: Boolean,
)

@Immutable
data class ChatWallpaper(
    val key: String,
    @param:StringRes val titleRes: Int,
    val light: WallpaperStyle,
    val dark: WallpaperStyle,
)

@Immutable
data class BubbleColor(
    val key: String,
    @param:StringRes val titleRes: Int,
    val color: Color,
    val onColor: Color = Color.White,
)

@Immutable
data class ChatThemePreset(
    val key: String,
    @param:StringRes val titleRes: Int,
    val wallpaperKey: String,
    val bubbleColorKey: String,
)

@Immutable
data class ChatColors(
    val wallpaper: WallpaperStyle,
    val outgoing: Color,
    val onOutgoing: Color,
    val outgoingMeta: Color,
    val incoming: Color,
    val onIncoming: Color,
    val incomingMeta: Color,
    val accent: Color,
    val chip: Color,
    val onChip: Color,
)

object ChatPalette {

    val wallpapers: List<ChatWallpaper> = listOf(
        ChatWallpaper(
            key = "classic",
            titleRes = R.string.chats_wallpaper_classic,
            light = WallpaperStyle(
                colors = listOf(Color(0xFFEEF0FA), Color(0xFFE2E6F6)),
                pattern = WallpaperPattern.Dots,
                patternColor = Color(0xFF5B5BD6).copy(alpha = 0.10f),
                isDark = false,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF12131B), Color(0xFF1A1C28)),
                pattern = WallpaperPattern.Dots,
                patternColor = Color(0xFFB9B8FF).copy(alpha = 0.07f),
                isDark = true,
            ),
        ),
        ChatWallpaper(
            key = "ocean",
            titleRes = R.string.chats_wallpaper_ocean,
            light = WallpaperStyle(
                colors = listOf(Color(0xFFDDF3FB), Color(0xFFB8E1F3), Color(0xFFCFE6F8)),
                pattern = WallpaperPattern.Waves,
                patternColor = Color(0xFF1A7FB5).copy(alpha = 0.12f),
                isDark = false,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF0A1C2A), Color(0xFF0F2E45)),
                pattern = WallpaperPattern.Waves,
                patternColor = Color(0xFF7FD3FF).copy(alpha = 0.08f),
                isDark = true,
            ),
        ),
        ChatWallpaper(
            key = "sunset",
            titleRes = R.string.chats_wallpaper_sunset,
            light = WallpaperStyle(
                colors = listOf(Color(0xFFFFE6D5), Color(0xFFFFD3DE), Color(0xFFF0D9F7)),
                pattern = WallpaperPattern.Bubbles,
                patternColor = Color(0xFFFFFFFF).copy(alpha = 0.35f),
                isDark = false,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF2A1520), Color(0xFF3A1B30), Color(0xFF2B1838)),
                pattern = WallpaperPattern.Bubbles,
                patternColor = Color(0xFFFF9EC0).copy(alpha = 0.07f),
                isDark = true,
            ),
        ),
        ChatWallpaper(
            key = "forest",
            titleRes = R.string.chats_wallpaper_forest,
            light = WallpaperStyle(
                colors = listOf(Color(0xFFE6F4E3), Color(0xFFCDEAD5)),
                pattern = WallpaperPattern.Diagonal,
                patternColor = Color(0xFF2E7D4F).copy(alpha = 0.08f),
                isDark = false,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF0E1C15), Color(0xFF153024)),
                pattern = WallpaperPattern.Diagonal,
                patternColor = Color(0xFF8EE0AE).copy(alpha = 0.06f),
                isDark = true,
            ),
        ),
        ChatWallpaper(
            key = "lavender",
            titleRes = R.string.chats_wallpaper_lavender,
            light = WallpaperStyle(
                colors = listOf(Color(0xFFF0E8FF), Color(0xFFE1D6FB)),
                pattern = WallpaperPattern.Bubbles,
                patternColor = Color(0xFF8B5CF6).copy(alpha = 0.08f),
                isDark = false,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF1B1530), Color(0xFF261D42)),
                pattern = WallpaperPattern.Bubbles,
                patternColor = Color(0xFFC4B5FD).copy(alpha = 0.07f),
                isDark = true,
            ),
        ),
        ChatWallpaper(
            key = "midnight",
            titleRes = R.string.chats_wallpaper_midnight,
            light = WallpaperStyle(
                colors = listOf(Color(0xFF2C3354), Color(0xFF1A1F3A), Color(0xFF14172B)),
                pattern = WallpaperPattern.Stars,
                patternColor = Color(0xFFFFFFFF).copy(alpha = 0.55f),
                isDark = true,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF151933), Color(0xFF0B0D1C)),
                pattern = WallpaperPattern.Stars,
                patternColor = Color(0xFFFFFFFF).copy(alpha = 0.45f),
                isDark = true,
            ),
        ),
        ChatWallpaper(
            key = "plain",
            titleRes = R.string.chats_wallpaper_plain,
            light = WallpaperStyle(
                colors = listOf(Color(0xFFF4F5F9)),
                pattern = WallpaperPattern.None,
                patternColor = Color.Transparent,
                isDark = false,
            ),
            dark = WallpaperStyle(
                colors = listOf(Color(0xFF15161C)),
                pattern = WallpaperPattern.None,
                patternColor = Color.Transparent,
                isDark = true,
            ),
        ),
    )

    val bubbleColors: List<BubbleColor> = listOf(
        BubbleColor("indigo", R.string.chats_color_indigo, Color(0xFF4F46E5)),
        BubbleColor("sky", R.string.chats_color_sky, Color(0xFF2F80ED)),
        BubbleColor("teal", R.string.chats_color_teal, Color(0xFF0D9488)),
        BubbleColor("emerald", R.string.chats_color_emerald, Color(0xFF1F9D63)),
        BubbleColor("amber", R.string.chats_color_amber, Color(0xFFE38B12)),
        BubbleColor("rose", R.string.chats_color_rose, Color(0xFFD9506F)),
        BubbleColor("violet", R.string.chats_color_violet, Color(0xFF8B5CF6)),
        BubbleColor("graphite", R.string.chats_color_graphite, Color(0xFF3D4250)),
    )

    val themes: List<ChatThemePreset> = listOf(
        ChatThemePreset("classic", R.string.chats_theme_classic, "classic", "indigo"),
        ChatThemePreset("ocean", R.string.chats_theme_ocean, "ocean", "sky"),
        ChatThemePreset("sunset", R.string.chats_theme_sunset, "sunset", "rose"),
        ChatThemePreset("forest", R.string.chats_theme_forest, "forest", "emerald"),
        ChatThemePreset("lavender", R.string.chats_theme_lavender, "lavender", "violet"),
        ChatThemePreset("midnight", R.string.chats_theme_midnight, "midnight", "teal"),
    )

    fun wallpaper(key: String): ChatWallpaper = wallpapers.firstOrNull { it.key == key } ?: wallpapers.first()

    fun bubbleColor(key: String): BubbleColor = bubbleColors.firstOrNull { it.key == key } ?: bubbleColors.first()

    fun appearanceOf(theme: ChatThemePreset): ChatAppearance = ChatAppearance(
        themeKey = theme.key,
        wallpaperKey = theme.wallpaperKey,
        bubbleColorKey = theme.bubbleColorKey,
    )

    fun colors(wallpaper: ChatWallpaper, bubble: BubbleColor, darkTheme: Boolean): ChatColors {
        val style = if (darkTheme) wallpaper.dark else wallpaper.light
        return if (style.isDark) {
            ChatColors(
                wallpaper = style,
                outgoing = bubble.color,
                onOutgoing = bubble.onColor,
                outgoingMeta = bubble.onColor.copy(alpha = 0.72f),
                incoming = Color(0xFF262B3B),
                onIncoming = Color(0xFFECEDF6),
                incomingMeta = Color(0xFFECEDF6).copy(alpha = 0.55f),
                accent = bubble.color.lighten(0.35f),
                chip = Color.White.copy(alpha = 0.14f),
                onChip = Color.White,
            )
        } else {
            ChatColors(
                wallpaper = style,
                outgoing = bubble.color,
                onOutgoing = bubble.onColor,
                outgoingMeta = bubble.onColor.copy(alpha = 0.75f),
                incoming = Color.White,
                onIncoming = Color(0xFF1B1C24),
                incomingMeta = Color(0xFF1B1C24).copy(alpha = 0.45f),
                accent = bubble.color,
                chip = Color.Black.copy(alpha = 0.22f),
                onChip = Color.White,
            )
        }
    }

}

@Composable
fun rememberChatColors(appearance: ChatAppearance): ChatColors {
    val darkTheme = isSystemInDarkTheme()
    return remember(appearance, darkTheme) {
        ChatPalette.colors(
            wallpaper = ChatPalette.wallpaper(appearance.wallpaperKey),
            bubble = ChatPalette.bubbleColor(appearance.bubbleColorKey),
            darkTheme = darkTheme,
        )
    }
}

fun Modifier.chatWallpaper(style: WallpaperStyle): Modifier = drawWithCache {
    val brush = if (style.colors.size == 1) {
        Brush.linearGradient(listOf(style.colors[0], style.colors[0]))
    } else {
        Brush.linearGradient(
            colors = style.colors,
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
    }
    val color = style.patternColor
    onDrawBehind {
        val random = Random(PATTERN_SEED)
        drawRect(brush)
        when (style.pattern) {
            WallpaperPattern.None -> Unit
            WallpaperPattern.Dots -> {
                val step = 22.dp.toPx()
                val radius = 1.6.dp.toPx()
                var row = 0
                var y = step / 2
                while (y < size.height) {
                    var x = if (row % 2 == 0) step / 2 else step
                    while (x < size.width) {
                        drawCircle(color, radius, Offset(x, y))
                        x += step
                    }
                    y += step * 0.9f
                    row++
                }
            }
            WallpaperPattern.Waves -> {
                val spacing = 34.dp.toPx()
                val amplitude = 7.dp.toPx()
                val wavelength = 120.dp.toPx()
                val stroke = Stroke(width = 1.5.dp.toPx())
                var baseline = spacing / 2
                var index = 0
                while (baseline < size.height + amplitude) {
                    val path = Path()
                    val phase = index * 0.9f
                    var x = 0f
                    path.moveTo(0f, baseline + amplitude * sin(phase))
                    while (x <= size.width) {
                        x += 6.dp.toPx()
                        val angle = (x / wavelength) * 2f * PI.toFloat() + phase
                        path.lineTo(x, baseline + amplitude * sin(angle))
                    }
                    drawPath(path, color, style = stroke)
                    baseline += spacing
                    index++
                }
            }
            WallpaperPattern.Bubbles -> {
                val count = ((size.width * size.height) / (90.dp.toPx() * 90.dp.toPx())).toInt()
                    .coerceIn(8, 80)
                repeat(count) {
                    val radius = (10 + random.nextInt(34)).dp.toPx()
                    val center = Offset(
                        random.nextFloat() * size.width,
                        random.nextFloat() * size.height,
                    )
                    if (it % 3 == 0) {
                        drawCircle(color, radius, center, style = Stroke(width = 1.5.dp.toPx()))
                    } else {
                        drawCircle(color, radius, center)
                    }
                }
            }
            WallpaperPattern.Diagonal -> {
                val spacing = 26.dp.toPx()
                val stroke = 1.2.dp.toPx()
                var start = -size.height
                while (start < size.width) {
                    drawLine(
                        color = color,
                        start = Offset(start, size.height),
                        end = Offset(start + size.height, 0f),
                        strokeWidth = stroke,
                    )
                    start += spacing
                }
            }
            WallpaperPattern.Stars -> {
                val count = ((size.width * size.height) / (38.dp.toPx() * 38.dp.toPx())).toInt()
                    .coerceIn(20, 260)
                repeat(count) {
                    val center = Offset(
                        random.nextFloat() * size.width,
                        random.nextFloat() * size.height,
                    )
                    val radius = (0.6f + random.nextFloat() * 1.4f).dp.toPx()
                    drawCircle(color.copy(alpha = color.alpha * (0.3f + random.nextFloat() * 0.7f)), radius, center)
                }
            }
        }
    }
}

private fun Color.lighten(fraction: Float): Color = Color(
    red = red + (1f - red) * fraction,
    green = green + (1f - green) * fraction,
    blue = blue + (1f - blue) * fraction,
    alpha = alpha,
)

private const val PATTERN_SEED = 7
