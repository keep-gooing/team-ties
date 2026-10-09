package com.oleshchuk.teamties.feature.chats.presentation

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.presentation.conversation.ChatAppearanceSheet
import com.oleshchuk.teamties.feature.chats.presentation.conversation.ChatColors
import com.oleshchuk.teamties.feature.chats.presentation.conversation.ConversationItem
import com.oleshchuk.teamties.feature.chats.presentation.conversation.MessageBubble
import com.oleshchuk.teamties.feature.chats.presentation.conversation.MessageComposer
import com.oleshchuk.teamties.feature.chats.presentation.conversation.MessageTimeFormatter
import com.oleshchuk.teamties.feature.chats.presentation.conversation.PendingMessage
import com.oleshchuk.teamties.feature.chats.presentation.conversation.buildConversationItems
import com.oleshchuk.teamties.feature.chats.presentation.conversation.chatWallpaper
import com.oleshchuk.teamties.feature.chats.presentation.conversation.rememberChatColors
import com.oleshchuk.teamties.feature.chats.presentation.conversation.rememberMessageTimeFormatter
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskCreationEffect
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskFromChatSheet
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskSource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

fun ScreenScope.chatRoomScreen(chatId: String, chatTitle: String) {
    val viewModel: ChatRoomViewModel = viewModel()
    toolbar {
        title = chatTitle
        action {
            icon = Icons.Outlined.Palette
            onClick = viewModel::showAppearancePicker
        }
    }
    content {
        LaunchedEffect(chatId) { viewModel.load(chatId) }
        AutoRefresh(onRefresh = viewModel::refresh)
        val snackbarHostState = remember { SnackbarHostState() }
        TaskCreationEffect(viewModel.taskEvents, snackbarHostState, viewModel::openTask)

        val container: Container<ImmutableList<Message>> by viewModel.stateFlow.collectAsState()
        val pending: ImmutableList<PendingMessage> by viewModel.pendingMessages.collectAsState()
        val appearance: ChatAppearance by viewModel.appearance.collectAsState()
        val isPickerVisible: Boolean by viewModel.isAppearancePickerVisible.collectAsState()
        val taskSource: Message? by viewModel.taskSource.collectAsState()
        val isCreatingTask: Boolean by viewModel.isCreatingTask.collectAsState()
        val colors = rememberChatColors(appearance)
        val context = LocalContext.current
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()

        val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) viewModel.sendPicked(context, uri, Attachment.Kind.Image)
        }
        val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) viewModel.sendPicked(context, uri, Attachment.Kind.File)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .chatWallpaper(colors.wallpaper),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
            ) {
                ContainerView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    container = container,
                ) { messages ->
                    if (messages.isEmpty() && pending.isEmpty()) {
                        EmptyConversation(colors)
                    } else {
                        Conversation(
                            messages = messages,
                            pending = pending,
                            colors = colors,
                            listState = listState,
                            viewModel = viewModel,
                        )
                    }
                }
                SnackbarHost(hostState = snackbarHostState)
                MessageComposer(
                    accent = colors.outgoing,
                    onSend = {
                        viewModel.send(it)
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    onPickImage = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onPickFile = { filePicker.launch(arrayOf("*/*")) },
                )
            }
        }

        taskSource?.let { message ->
            TaskFromChatSheet(
                initialDraft = remember(message.id) { viewModel.draftFromMessage(message) },
                parseDraft = viewModel::parseTaskDraft,
                findSimilar = viewModel::findSimilarTasks,
                onCreate = viewModel::createTask,
                onDismiss = viewModel::dismissTaskSheet,
                source = TaskSource(sender = message.sender, text = message.taskText),
                isCreating = isCreatingTask,
                onOpenTask = viewModel::openTask,
            )
        }

        if (isPickerVisible) {
            ChatAppearanceSheet(
                appearance = appearance,
                onAppearanceChange = viewModel::updateAppearance,
                onDismiss = viewModel::hideAppearancePicker,
            )
        }
    }
}

@Composable
private fun AutoRefresh(onRefresh: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(REFRESH_INTERVAL_MILLIS)
                onRefresh()
            }
        }
    }
}

@Composable
private fun Conversation(
    messages: ImmutableList<Message>,
    pending: ImmutableList<PendingMessage>,
    colors: ChatColors,
    listState: LazyListState,
    viewModel: ChatRoomViewModel,
) {
    val timeFormatter = rememberMessageTimeFormatter()
    val items = remember(messages, pending, timeFormatter) {
        buildConversationItems(messages, pending, timeFormatter::day).asReversed()
    }
    val newestKey = items.firstOrNull()?.key
    LaunchedEffect(newestKey) {
        if (listState.firstVisibleItemIndex <= 2) {
            listState.animateScrollToItem(0)
        }
    }
    LazyColumn(
        state = listState,
        reverseLayout = true,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
    ) {
        items(items, key = { it.key }, contentType = { it::class }) { item ->
            when (item) {
                is ConversationItem.DayHeader -> DayHeader(
                    label = timeFormatter.dayLabel(item.date),
                    colors = colors,
                )
                is ConversationItem.Bubble -> ConversationBubble(
                    item = item,
                    colors = colors,
                    timeFormatter = timeFormatter,
                    viewModel = viewModel,
                    modifier = Modifier.padding(top = if (item.isFirstInGroup) 8.dp else 2.dp),
                )
            }
        }
    }
}

@Composable
private fun ConversationBubble(
    item: ConversationItem.Bubble,
    colors: ChatColors,
    timeFormatter: MessageTimeFormatter,
    viewModel: ChatRoomViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val message = item.message
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        MessageBubble(
            item = item,
            colors = colors,
            timeFormatter = timeFormatter,
            resolveAttachment = viewModel::resolveAttachment,
            onClick = {
                val attachment = message.attachment
                when {
                    item.status == ConversationItem.Status.Failed -> viewModel.retry(message.id)
                    attachment != null -> scope.launch {
                        val source = viewModel.resolveAttachment(attachment)
                        if (source == null) {
                            Toast.makeText(context, R.string.chats_attachment_unavailable, Toast.LENGTH_SHORT).show()
                        } else {
                            context.openAttachment(source, attachment)
                        }
                    }
                }
            },
            onLongClick = { menuExpanded = true },
        )
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            shape = RoundedCornerShape(16.dp),
        ) {
            if (item.status == ConversationItem.Status.Failed) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chats_retry)) },
                    onClick = {
                        menuExpanded = false
                        viewModel.retry(message.id)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chats_discard)) },
                    onClick = {
                        menuExpanded = false
                        viewModel.discard(message.id)
                    },
                )
            }
            if (item.status == ConversationItem.Status.Sent && message.canBecomeTask) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chats_create_task)) },
                    leadingIcon = { Icon(Icons.Outlined.AddTask, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        viewModel.startTaskFromMessage(message)
                    },
                )
            }
            if (message.text.isNotBlank()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chats_copy)) },
                    leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        scope.launch {
                            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, message.text)))
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DayHeader(label: String, colors: ChatColors) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onChip,
            modifier = Modifier
                .background(colors.chip, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun EmptyConversation(colors: ChatColors) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.chats_conversation_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onChip,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(32.dp)
                .background(colors.chip, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

private fun ChatRoomViewModel.sendPicked(context: Context, uri: Uri, kind: Attachment.Kind) {
    val resolver = context.contentResolver
    val (name, size) = resolver
        .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
        ?.use { cursor ->
            if (cursor.moveToFirst()) {
                val name = cursor.getString(0)
                val size = if (cursor.isNull(1)) null else cursor.getLong(1)
                name to size
            } else {
                null
            }
        }
        ?: (null to null)
    sendAttachment(
        contentUri = uri.toString(),
        kind = kind,
        name = name ?: uri.lastPathSegment.orEmpty(),
        mimeType = resolver.getType(uri),
        sizeBytes = size,
    )
}

private fun Context.openAttachment(source: String, attachment: Attachment) {
    val uri = if (source.startsWith("/")) {
        FileProvider.getUriForFile(this, "$packageName$FILE_PROVIDER_SUFFIX", File(source))
    } else {
        source.toUri()
    }
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, attachment.mimeType ?: contentResolver.getType(uri) ?: "*/*")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        startActivity(Intent.createChooser(intent, attachment.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.chats_attachment_no_app, Toast.LENGTH_SHORT).show()
    }
}

private const val REFRESH_INTERVAL_MILLIS = 4_000L
private const val FILE_PROVIDER_SUFFIX = ".chats.files"
