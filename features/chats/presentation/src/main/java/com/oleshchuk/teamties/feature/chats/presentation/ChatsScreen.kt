package com.oleshchuk.teamties.feature.chats.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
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
import com.oleshchuk.teamties.core.theme.formatChatListTime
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
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskCreationEffect
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskFromChatSheet
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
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
        LaunchedEffect(Unit) { viewModel.refresh() }
        TaskCreationEffect(viewModel.taskEvents)
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            enablePullToRefresh = true,
            container = container,
        ) { state ->
            ChatsContent(
                state = state,
                onAction = viewModel::executeAction,
                findSimilarTasks = viewModel::findSimilarTasks,
                createTaskDraft = viewModel::draftFromChat,
                parseTaskDraft = viewModel::parseTaskDraft,
            )
        }
    }
}

@Composable
internal fun BoxScope.ChatsContent(
    state: State,
    onAction: (ChatsAction) -> Unit = {},
    findSimilarTasks: suspend (String) -> List<Task> = { emptyList() },
    createTaskDraft: (Chat) -> TaskDraft = { TaskDraft(summary = it.title) },
    parseTaskDraft: (String) -> TaskDraft = { TaskDraft(summary = it) },
) {
    if (state.hasChats) {
        ChatsList(
            chats = state.chats,
            isUnreadOnly = state.isUnreadOnly,
            unreadChatCount = state.unreadChatCount,
            onToggleUnreadFilter = { onAction(ChatsAction.ToggleUnreadFilter) },
            onOpenChat = { chatId, title -> onAction(ChatsAction.OpenChat(chatId, title)) },
            onDeleteChat = { onAction(ChatsAction.DeleteChat(it)) },
            onCreateTask = { chatId, draft -> onAction(ChatsAction.CreateTask(chatId, draft)) },
            findSimilarTasks = findSimilarTasks,
            createTaskDraft = createTaskDraft,
            parseTaskDraft = parseTaskDraft,
        )
        FloatingActionButton(
            onClick = { onAction(ChatsAction.CreateChat) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(Dimens.MediumPadding),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.chats_create_chat))
        }
    } else {
        EmptyChats(onCreateChat = { onAction(ChatsAction.CreateChat) })
    }
}

@Composable
private fun ChatsList(
    chats: ImmutableList<UiChat>,
    isUnreadOnly: Boolean,
    unreadChatCount: Int,
    onToggleUnreadFilter: () -> Unit,
    onOpenChat: (chatId: Id, title: String) -> Unit,
    onDeleteChat: (chat: Chat) -> Unit,
    onCreateTask: (chatId: Id, draft: TaskDraft) -> Unit,
    findSimilarTasks: suspend (String) -> List<Task>,
    createTaskDraft: (Chat) -> TaskDraft,
    parseTaskDraft: (String) -> TaskDraft,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        item(key = "unread_filter") {
            FilterChip(
                modifier = Modifier.padding(horizontal = Dimens.MediumPadding),
                selected = isUnreadOnly,
                onClick = onToggleUnreadFilter,
                label = { Text(stringResource(R.string.chats_filter_unread, unreadChatCount)) },
            )
        }
        if (chats.isEmpty()) {
            item(key = "unread_empty") {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.MediumPadding),
                    text = stringResource(R.string.chats_filter_unread_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        items(
            items = chats,
            key = { it.id.value }
        ) { chat ->
            ChatItem(
                chat = chat,
                modifier = Modifier.animateItem(),
                onOpenChat = { onOpenChat(chat.id, chat.title) },
                onDeleteChat = { onDeleteChat(chat.origin) },
                onCreateTask = { draft -> onCreateTask(chat.id, draft) },
                findSimilarTasks = findSimilarTasks,
                createTaskDraft = { createTaskDraft(chat.origin) },
                parseTaskDraft = parseTaskDraft,
            )
            HorizontalDivider(
                modifier = Modifier.padding(start = 86.dp, end = Dimens.MediumPadding),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatItem(
    chat: UiChat,
    onOpenChat: () -> Unit,
    onDeleteChat: () -> Unit,
    onCreateTask: (draft: TaskDraft) -> Unit,
    findSimilarTasks: suspend (String) -> List<Task>,
    createTaskDraft: () -> TaskDraft,
    parseTaskDraft: (String) -> TaskDraft,
    modifier: Modifier,
) {
    var showCreateTaskDialog by remember { mutableStateOf(false) }
    if (showCreateTaskDialog) {
        TaskFromChatSheet(
            initialDraft = remember(chat.id) { createTaskDraft() },
            parseDraft = parseTaskDraft,
            findSimilar = findSimilarTasks,
            onCreate = {
                onCreateTask(it)
                showCreateTaskDialog = false
            },
            onDismiss = { showCreateTaskDialog = false },
        )
    }
    var expanded by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val unread = chat.hasUnreadMessages
    Box(modifier = modifier.fillMaxWidth().enabledAlpha(chat.isEnabled)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    enabled = chat.isEnabled,
                    onClick = onOpenChat,
                    onLongClick = { expanded = true },
                )
                .padding(horizontal = Dimens.MediumPadding, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarImageView(
                imageSource = chat.imageSource,
                name = chat.title,
                modifier = Modifier.size(56.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chat.title,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                    )
                    val timeLabel = formatChatListTime(chat.lastMessageAt)
                    if (timeLabel.isNotEmpty()) {
                        Text(
                            text = timeLabel,
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (unread) scheme.primary else scheme.outline,
                            maxLines = 1,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chat.lastMessage ?: stringResource(R.string.chats_no_messages),
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (unread) FontWeight.Medium else FontWeight.Normal,
                        color = if (unread) scheme.onSurface else scheme.onSurfaceVariant,
                    )
                    if (unread) {
                        CounterBadge(
                            count = chat.unreadMessageCount,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                }
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(Dimens.MediumPadding, 0.dp),
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.chats_create_task)) },
                leadingIcon = { Icon(Icons.Outlined.TaskAlt, contentDescription = null) },
                onClick = {
                    showCreateTaskDialog = true
                    expanded = false
                },
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.chats_delete_chat),
                        color = scheme.error,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = scheme.error)
                },
                onClick = {
                    onDeleteChat()
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun BoxScope.EmptyChats(onCreateChat: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(horizontal = 40.dp)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = null,
            )
        }
        Text(
            text = stringResource(R.string.chats_empty_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onCreateChat) {
            Text(text = stringResource(R.string.chats_create_chat))
        }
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
            title = "Bob Brown",
            lastMessage = "Can you retest PROJ-1 once it's deployed?",
            unreadMessageCount = 20,
        ).let { UiChat(it, isEnabled = true) },
        Chat.Default(
            id = Id(2),
            title = "Carol Clarke",
            lastMessage = "Please don't forget the unit tests for PROJ-2.",
            unreadMessageCount = 2,
        ).let { UiChat(it, isEnabled = false) },
        Chat.Default(
            id = Id(3),
            title = "Alice Anderson",
            lastMessage = "Of course, just add me as a reviewer.",
            unreadMessageCount = 0,
        ).let { UiChat(it, isEnabled = true) },
    )
}
