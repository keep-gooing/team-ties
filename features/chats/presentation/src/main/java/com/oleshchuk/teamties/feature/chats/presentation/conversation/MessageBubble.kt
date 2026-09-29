package com.oleshchuk.teamties.feature.chats.presentation.conversation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.presentation.R
import com.oleshchuk.teamties.feature.chats.presentation.conversation.ConversationItem.Status
import java.io.File
import kotlin.math.max

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    item: ConversationItem.Bubble,
    colors: ChatColors,
    timeFormatter: MessageTimeFormatter,
    resolveAttachment: suspend (Attachment) -> String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = item.message
    val isMine = message.isMine
    val background = if (isMine) colors.outgoing else colors.incoming
    val content = if (isMine) colors.onOutgoing else colors.onIncoming
    val meta = if (isMine) colors.outgoingMeta else colors.incomingMeta
    val shape = bubbleShape(isMine, item.isFirstInGroup, item.isLastInGroup)
    val time = timeFormatter.clock(message.sentAt)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (isMine) 56.dp else 0.dp,
                end = if (isMine) 0.dp else 56.dp,
            ),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = BubbleMaxWidth)
                .clip(shape)
                .background(background)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        ) {
            val attachment = message.attachment
            if (attachment != null && attachment.kind == Attachment.Kind.Image) {
                ImageAttachment(
                    attachment = attachment,
                    isMine = isMine,
                    showSender = !isMine && item.isFirstInGroup,
                    sender = message.sender,
                    colors = colors,
                    time = time,
                    status = item.status,
                    resolveAttachment = resolveAttachment,
                )
            } else {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 10.dp, top = 7.dp, bottom = 6.dp),
                ) {
                    if (!isMine && item.isFirstInGroup) {
                        SenderName(message.sender, colors.accent)
                    }
                    if (attachment != null) {
                        FileAttachment(
                            attachment = attachment,
                            contentColor = content,
                            iconBackground = if (isMine) colors.onOutgoing.copy(alpha = 0.2f) else colors.accent,
                            metaColor = meta,
                        )
                        MessageMeta(
                            time = time,
                            status = item.status,
                            isMine = isMine,
                            color = meta,
                            modifier = Modifier.align(Alignment.End),
                        )
                    } else {
                        TextWithMeta(
                            text = message.text,
                            textColor = content,
                            meta = {
                                MessageMeta(time = time, status = item.status, isMine = isMine, color = meta)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SenderName(name: String, color: Color) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(bottom = 2.dp),
    )
}

@Composable
private fun TextWithMeta(
    text: String,
    textColor: Color,
    meta: @Composable () -> Unit,
) {
    val layoutHolder = remember { arrayOfNulls<TextLayoutResult>(1) }
    Layout(
        content = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                onTextLayout = { layoutHolder[0] = it },
            )
            meta()
        },
    ) { measurables, constraints ->
        val textPlaceable = measurables[0].measure(constraints.copy(minWidth = 0))
        val metaPlaceable = measurables[1].measure(constraints.copy(minWidth = 0))
        val gap = MetaGap.roundToPx()
        val layout = layoutHolder[0]
        val lastLineWidth = layout
            ?.let { it.getLineRight(it.lineCount - 1) - it.getLineLeft(it.lineCount - 1) }
            ?.toInt()
            ?: textPlaceable.width
        val isSingleLine = (layout?.lineCount ?: 1) == 1
        val fitsInline = lastLineWidth + gap + metaPlaceable.width <= constraints.maxWidth
        val width: Int
        val height: Int
        val metaX: Int
        val metaY: Int
        if (fitsInline) {
            width = if (isSingleLine) {
                textPlaceable.width + gap + metaPlaceable.width
            } else {
                max(textPlaceable.width, lastLineWidth + gap + metaPlaceable.width)
            }
            height = max(textPlaceable.height, metaPlaceable.height)
            metaX = width - metaPlaceable.width
            metaY = height - metaPlaceable.height
        } else {
            width = max(textPlaceable.width, metaPlaceable.width)
            height = textPlaceable.height + metaPlaceable.height
            metaX = width - metaPlaceable.width
            metaY = textPlaceable.height
        }
        layout(width.coerceIn(constraints.minWidth, constraints.maxWidth), height) {
            textPlaceable.placeRelative(0, 0)
            metaPlaceable.placeRelative(metaX, metaY)
        }
    }
}

@Composable
private fun MessageMeta(
    time: String,
    status: Status,
    isMine: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
        if (isMine) {
            StatusIcon(status, color)
        }
    }
}

@Composable
private fun StatusIcon(status: Status, color: Color) {
    when (status) {
        Status.Sent -> Icon(
            imageVector = Icons.Filled.Done,
            contentDescription = stringResource(R.string.chats_status_sent),
            tint = color,
            modifier = Modifier.size(14.dp),
        )
        Status.Sending -> Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = stringResource(R.string.chats_status_sending),
            tint = color,
            modifier = Modifier.size(13.dp),
        )
        Status.Failed -> Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = stringResource(R.string.chats_status_failed),
            tint = Color(0xFFFFB4AB),
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun ImageAttachment(
    attachment: Attachment,
    isMine: Boolean,
    showSender: Boolean,
    sender: String,
    colors: ChatColors,
    time: String,
    status: Status,
    resolveAttachment: suspend (Attachment) -> String?,
) {
    val ratio = remember(attachment) {
        val width = attachment.width
        val height = attachment.height
        if (width != null && height != null && width > 0 && height > 0) {
            (width.toFloat() / height).coerceIn(0.6f, 1.8f)
        } else {
            DefaultImageRatio
        }
    }
    val source by produceState<String?>(initialValue = null, attachment) {
        value = resolveAttachment(attachment) ?: FAILED
    }
    Column {
        if (showSender) {
            Box(Modifier.padding(start = 12.dp, end = 12.dp, top = 7.dp)) {
                SenderName(sender, colors.accent)
            }
        }
        Box(
            modifier = Modifier
                .width(BubbleMaxWidth)
                .aspectRatio(ratio)
                .padding(3.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color.Black.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            when (val model = source) {
                null -> CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = colors.accent,
                )
                FAILED -> BrokenImage()
                else -> SubcomposeAsyncImage(
                    model = if (model.startsWith("/")) File(model) else model,
                    contentDescription = attachment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    loading = {
                        Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp,
                                color = colors.accent,
                            )
                        }
                    },
                    error = { BrokenImage() },
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 7.dp, vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
                if (isMine) {
                    StatusIcon(status, Color.White)
                }
            }
        }
    }
}

@Composable
private fun BrokenImage() {
    Icon(
        imageVector = Icons.Outlined.BrokenImage,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.outline,
        modifier = Modifier.size(36.dp),
    )
}

@Composable
private fun FileAttachment(
    attachment: Attachment,
    contentColor: Color,
    iconBackground: Color,
    metaColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.InsertDriveFile,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.widthIn(max = 190.dp)) {
            Text(
                text = attachment.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.MiddleEllipsis,
            )
            Text(
                text = listOfNotNull(
                    attachment.sizeBytes?.let(::formatFileSize),
                    attachment.mimeType?.substringAfter('/')?.uppercase(),
                ).joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = metaColor,
            )
        }
    }
}

private fun bubbleShape(isMine: Boolean, isFirst: Boolean, isLast: Boolean): RoundedCornerShape {
    val large = 18.dp
    val joined = 6.dp
    val tail = 4.dp
    return if (isMine) {
        RoundedCornerShape(
            topStart = large,
            topEnd = if (isFirst) large else joined,
            bottomEnd = if (isLast) tail else joined,
            bottomStart = large,
        )
    } else {
        RoundedCornerShape(
            topStart = if (isFirst) large else joined,
            topEnd = large,
            bottomEnd = large,
            bottomStart = if (isLast) tail else joined,
        )
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val units = listOf("KB", "MB", "GB")
    var value = bytes / 1024.0
    var unit = 0
    while (value >= 1024 && unit < units.lastIndex) {
        value /= 1024
        unit++
    }
    return if (value >= 10) "%.0f %s".format(value, units[unit]) else "%.1f %s".format(value, units[unit])
}

private val BubbleMaxWidth = 280.dp
private val MetaGap = 8.dp
private const val DefaultImageRatio = 4f / 3f
private const val FAILED = "\u0000failed"
