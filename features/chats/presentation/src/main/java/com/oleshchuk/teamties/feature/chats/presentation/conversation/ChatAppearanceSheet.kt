package com.oleshchuk.teamties.feature.chats.presentation.conversation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.presentation.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatAppearanceSheet(
    appearance: ChatAppearance,
    onAppearanceChange: (ChatAppearance) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val darkTheme = isSystemInDarkTheme()
    val colors = rememberChatColors(appearance)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.chats_appearance_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(16.dp))
            ChatPreview(
                colors = colors,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(168.dp),
            )

            SectionTitle(R.string.chats_appearance_themes)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(ChatPalette.themes, key = { it.key }) { theme ->
                    val themeColors = ChatPalette.colors(
                        wallpaper = ChatPalette.wallpaper(theme.wallpaperKey),
                        bubble = ChatPalette.bubbleColor(theme.bubbleColorKey),
                        darkTheme = darkTheme,
                    )
                    val selected = appearance.themeKey == theme.key &&
                        appearance.wallpaperKey == theme.wallpaperKey &&
                        appearance.bubbleColorKey == theme.bubbleColorKey
                    SelectableTile(
                        title = stringResource(theme.titleRes),
                        selected = selected,
                        width = 92.dp,
                        height = 124.dp,
                        onClick = { onAppearanceChange(ChatPalette.appearanceOf(theme)) },
                    ) {
                        MiniConversation(themeColors)
                    }
                }
            }

            SectionTitle(R.string.chats_appearance_wallpapers)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(ChatPalette.wallpapers, key = { it.key }) { wallpaper ->
                    SelectableTile(
                        title = stringResource(wallpaper.titleRes),
                        selected = appearance.wallpaperKey == wallpaper.key,
                        width = 72.dp,
                        height = 104.dp,
                        onClick = { onAppearanceChange(appearance.copy(wallpaperKey = wallpaper.key)) },
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .chatWallpaper(if (darkTheme) wallpaper.dark else wallpaper.light)
                        )
                    }
                }
            }

            SectionTitle(R.string.chats_appearance_bubble_color)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(ChatPalette.bubbleColors, key = { it.key }) { bubble ->
                    ColorSwatch(
                        color = bubble.color,
                        title = stringResource(bubble.titleRes),
                        selected = appearance.bubbleColorKey == bubble.key,
                        onClick = { onAppearanceChange(appearance.copy(bubbleColorKey = bubble.key)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp),
    )
}

@Composable
private fun SelectableTile(
    title: String,
    selected: Boolean,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(width),
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .clip(shape)
                .border(
                    border = if (selected) {
                        BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    shape = shape,
                )
                .clickable(onClick = onClick),
        ) {
            content()
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun ColorSwatch(
    color: Color,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 3.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                shape = CircleShape,
            )
            .padding(if (selected) 5.dp else 0.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClickLabel = title, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ChatPreview(colors: ChatColors, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .chatWallpaper(colors.wallpaper)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
    ) {
        PreviewBubble(
            text = stringResource(R.string.chats_appearance_preview_incoming),
            background = colors.incoming,
            content = colors.onIncoming,
            isMine = false,
        )
        PreviewBubble(
            text = stringResource(R.string.chats_appearance_preview_outgoing),
            background = colors.outgoing,
            content = colors.onOutgoing,
            isMine = true,
        )
    }
}

@Composable
private fun PreviewBubble(text: String, background: Color, content: Color, isMine: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = content,
            modifier = Modifier
                .widthIn(max = 240.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMine) 16.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 16.dp,
                    )
                )
                .background(background)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun MiniConversation(colors: ChatColors) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .chatWallpaper(colors.wallpaper)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
    ) {
        MiniBubble(colors.incoming, widthFraction = 0.7f, alignEnd = false)
        MiniBubble(colors.outgoing, widthFraction = 0.6f, alignEnd = true)
        MiniBubble(colors.outgoing, widthFraction = 0.45f, alignEnd = true)
    }
}

@Composable
private fun MiniBubble(color: Color, widthFraction: Float, alignEnd: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(color),
        )
    }
}
