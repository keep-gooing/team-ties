package com.oleshchuk.teamties.feature.chats.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.AutoScaledText
import com.oleshchuk.teamties.core.theme.components.AvatarImageView
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.core.theme.components.CounterBadge
import com.oleshchuk.teamties.core.theme.modifiers.enabledAlpha
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.entities.hasUnreadMessages
import com.oleshchuk.teamties.feature.chats.presentation.ChatsViewModel.State
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

fun ScreenScope.chatsScreen() {
    val viewModel: ChatsViewModel = viewModel()
    toolbar {
        titleRes = R.string.chats_title
        action {
            icon = Icons.Default.Search
            onClick = { viewModel.executeAction(ChatsAction.OpenSearch) }
        }
        action {
            icon = Icons.Default.Checklist
            onClick = { viewModel.executeAction(ChatsAction.OpenTasks) }
        }
        action {
            icon = Icons.Default.People
            onClick = { viewModel.executeAction(ChatsAction.OpenDirectory) }
        }
        action {
            icon = Icons.Default.CalendarMonth
            onClick = { viewModel.executeAction(ChatsAction.OpenCalendar) }
        }
    }
    content {
        // Re-entering the list (e.g. coming back from a conversation) refreshes
        // it, so every row shows its latest message without opening the chat.
        LaunchedEffect(Unit) { viewModel.refresh() }
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            enablePullToRefresh = true,
            container = container,
        ) { state ->
            ChatsContent(
                state = state,
                onAction = viewModel::executeAction,
            )
        }
    }
}

@Composable
internal fun BoxScope.ChatsContent(
    state: State,
    onAction: (ChatsAction) -> Unit = {},
) {
    if (state.chats.isNotEmpty()) {
        ChatsList(
            chats = state.chats,
            onOpenChat = { chatId, title -> onAction(ChatsAction.OpenChat(chatId, title)) },
            onDeleteChat = { onAction(ChatsAction.DeleteChat(it)) },
            onCreateTask = { roomId, summary -> onAction(ChatsAction.CreateTask(roomId, summary)) },
        )
    } else {
        EmptyChats(onCreateChat = { onAction(ChatsAction.CreateChat) })
    }
}

@Composable
private fun ChatsList(
    chats: ImmutableList<UiChat>,
    onOpenChat: (chatId: Id, title: String) -> Unit,
    onDeleteChat: (chatId: Id) -> Unit,
    onCreateTask: (roomId: String, summary: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            items = chats,
            key = { it.id.value }
        ) { chat ->
            ChatItem(
                chat = chat,
                modifier = Modifier.animateItem(),
                onOpenChat = { onOpenChat(chat.id, chat.title) },
                onDeleteChat = { onDeleteChat(chat.id) },
                onCreateTask = { summary -> onCreateTask(chat.id.value, summary) },
            )
        }
    }
}

@Composable
private fun ChatItem(
    chat: UiChat,
    onOpenChat: () -> Unit,
    onDeleteChat: () -> Unit,
    onCreateTask: (summary: String) -> Unit,
    modifier: Modifier,
) {
    var showCreateTaskDialog by remember { mutableStateOf(false) }
    if (showCreateTaskDialog) {
        CreateTaskDialog(
            initialSummary = chat.lastMessage ?: chat.title,
            onConfirm = {
                onCreateTask(it)
                showCreateTaskDialog = false
            },
            onDismiss = { showCreateTaskDialog = false },
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .unreadMessagesBackground(chat.hasUnreadMessages)
            .enabledAlpha(chat.isEnabled)
            .clickable(enabled = chat.isEnabled, onClick = onOpenChat)
            .padding(
                top = Dimens.ExtraSmallPadding,
                bottom = Dimens.ExtraSmallPadding,
                start = Dimens.SmallPadding,
                end = Dimens.TinyPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarImageView(
            imageSource = chat.imageSource,
            name = chat.title,
            modifier = Modifier.size(Dimens.MediumAvatarSize),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace)
        ) {
            Text(
                text = chat.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = chat.lastMessage ?: stringResource(R.string.chats_no_messages),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (chat.hasUnreadMessages) {
            CounterBadge(chat.unreadMessageCount)
        }

        Box {
            var expanded by remember { mutableStateOf(false) }
            IconButton(
                onClick = { expanded = true },
                enabled = chat.isEnabled,
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Actions for ${chat.title}",
                    tint = MaterialTheme.colorScheme.outline,
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chats_create_task)) },
                    onClick = {
                        showCreateTaskDialog = true
                        expanded = false
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.chats_delete_chat)) },
                    onClick = {
                        onDeleteChat()
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun CreateTaskDialog(
    initialSummary: String,
    onConfirm: (summary: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var summary by remember { mutableStateOf(initialSummary) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chats_create_task)) },
        text = {
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text(stringResource(R.string.chats_create_task_summary)) },
                singleLine = false,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(summary.trim()) },
                enabled = summary.isNotBlank(),
            ) {
                Text(stringResource(R.string.chats_create_task_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.chats_create_task_cancel))
            }
        },
    )
}

@Composable
private fun BoxScope.EmptyChats(onCreateChat: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(Dimens.MediumPadding)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.Mail,
            modifier = Modifier.size(Dimens.MediumImageSize),
            tint = MaterialTheme.colorScheme.outline,
            contentDescription = null,
        )
        Text(
            text = stringResource(R.string.chats_empty_message),
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onCreateChat,
        ) {
            Text(text = stringResource(R.string.chats_create_chat))
        }
    }
}

@Composable
private fun Modifier.unreadMessagesBackground(
    hasUnreadMessages: Boolean
): Modifier {
    return if (hasUnreadMessages) {
        background(
            color = MaterialTheme.colorScheme.secondaryContainer,
        )
    } else {
        this
    }
}

@ScreenPreview
@Composable
private fun ChatsContentPreview() = PreviewScreenContent {
    Box(Modifier.fillMaxSize()) {
        ChatsContent(PreviewState)
    }
}

private data object PreviewState : State {
    override val chats: ImmutableList<UiChat> = persistentListOf(
        Chat.Default(
            id = Id(1),
            title = "John",
            lastMessage = "Hello!",
            unreadMessageCount = 20,
        ).let { UiChat(it, isEnabled = true) },
        Chat.Default(
            id = Id(2),
            title = "Jane",
            lastMessage = "Lorem Ipsum Test Test",
            unreadMessageCount = 2,
        ).let { UiChat(it, isEnabled = false) },
        Chat.Default(
            id = Id(3),
            title = "Gandalf the White",
            lastMessage = null,
            unreadMessageCount = 0,
        ).let { UiChat(it, isEnabled = true) },
    )
}
