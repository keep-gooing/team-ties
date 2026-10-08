package com.oleshchuk.teamties.feature.tasks.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.AvatarImageView
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.core.theme.components.SmallProgressIndicator
import com.oleshchuk.teamties.core.theme.formatDateTime
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import com.oleshchuk.teamties.feature.tasks.presentation.R
import com.oleshchuk.teamties.feature.tasks.presentation.components.DueDateLabel
import com.oleshchuk.teamties.feature.tasks.presentation.components.PriorityIcon
import com.oleshchuk.teamties.feature.tasks.presentation.components.StatusChip
import com.oleshchuk.teamties.feature.tasks.presentation.components.statusLabel
import com.oleshchuk.teamties.feature.tasks.presentation.components.label
import com.oleshchuk.teamties.feature.tasks.presentation.details.TaskDetailsViewModel.UiState
import java.time.LocalDate

fun ScreenScope.taskDetailsScreen(taskKey: String) {
    val viewModel: TaskDetailsViewModel = viewModel()
    toolbar {
        title = taskKey
    }
    content {
        LaunchedEffect(taskKey) { viewModel.load(taskKey) }
        val container: Container<TaskDetails> by viewModel.stateFlow.collectAsState()
        val ui: UiState by viewModel.uiFlow.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            enablePullToRefresh = true,
            container = container,
        ) { details ->
            TaskDetailsContent(
                details = details,
                ui = ui,
                today = LocalDate.now(),
                onTransition = viewModel::transition,
                onOpenChat = viewModel::openChat,
                onCommentDraftChange = viewModel::onCommentDraftChange,
                onSendComment = viewModel::sendComment,
            )
        }
    }
}

@Composable
internal fun TaskDetailsContent(
    details: TaskDetails,
    ui: UiState,
    today: LocalDate,
    onTransition: (TaskTransition) -> Unit = {},
    onOpenChat: () -> Unit = {},
    onCommentDraftChange: (String) -> Unit = {},
    onSendComment: () -> Unit = {},
) {
    val task = details.task
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.MediumPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
    ) {
        Header(task = task, today = today)

        if (details.transitions.isNotEmpty()) {
            TransitionsCard(
                transitions = details.transitions,
                pendingTransitionId = ui.pendingTransitionId,
                onTransition = onTransition,
            )
        }

        LinksRow(
            jiraUrl = task.url,
            hasChat = details.chatId != null,
            onOpenChat = onOpenChat,
        )

        DetailsCard(titleRes = R.string.tasks_details_section_info) {
            DetailRow(Icons.Default.Person, R.string.tasks_details_assignee,
                task.assignee ?: stringResource(R.string.tasks_unassigned))
            DetailRow(Icons.Default.PersonOutline, R.string.tasks_details_reporter, details.reporter)
            DetailRow(Icons.Default.Flag, R.string.tasks_details_priority, task.priority?.label())
            DetailRow(Icons.Default.CalendarMonth, R.string.tasks_details_created,
                formatDateTime(details.createdAtMillis).ifEmpty { null })
        }

        details.description?.let { description ->
            DetailsCard(titleRes = R.string.tasks_details_section_description) {
                Text(text = description, style = MaterialTheme.typography.bodyLarge)
            }
        }

        CommentsCard(
            comments = details.comments,
            draft = ui.commentDraft,
            isSending = ui.isSendingComment,
            onDraftChange = onCommentDraftChange,
            onSend = onSendComment,
        )
    }
}

@Composable
private fun Header(task: Task, today: LocalDate) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            task.priority?.let { PriorityIcon(it) }
            StatusChip(status = task.status)
            DueDateLabel(task = task, today = today)
        }
        Text(
            text = task.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransitionsCard(
    transitions: List<TaskTransition>,
    pendingTransitionId: String?,
    onTransition: (TaskTransition) -> Unit,
) {
    DetailsCard(titleRes = R.string.tasks_details_section_move) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
        ) {
            transitions.forEach { transition ->
                FilledTonalButton(
                    onClick = { onTransition(transition) },
                    enabled = pendingTransitionId == null,
                ) {
                    if (pendingTransitionId == transition.id) {
                        SmallProgressIndicator(Modifier.size(Dimens.MediumIconSize))
                    } else {
                        Text(statusLabel(transition.targetStatus.name))
                    }
                }
            }
        }
    }
}

@Composable
private fun LinksRow(
    jiraUrl: String,
    hasChat: Boolean,
    onOpenChat: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        if (jiraUrl.isNotBlank()) {
            OutlinedButton(
                onClick = { runCatching { uriHandler.openUri(jiraUrl) } },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                Text(
                    text = stringResource(R.string.tasks_details_open_in_jira),
                    modifier = Modifier.padding(start = Dimens.SmallSpace),
                )
            }
        }
        if (hasChat) {
            OutlinedButton(
                onClick = onOpenChat,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                Text(
                    text = stringResource(R.string.tasks_details_open_chat),
                    modifier = Modifier.padding(start = Dimens.SmallSpace),
                )
            }
        }
    }
}

@Composable
private fun CommentsCard(
    comments: List<TaskComment>,
    draft: String,
    isSending: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    DetailsCard(titleRes = R.string.tasks_details_section_comments) {
        if (comments.isEmpty()) {
            Text(
                text = stringResource(R.string.tasks_details_no_comments),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
            )
        }
        comments.forEach { comment -> CommentItem(comment) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                placeholder = { Text(stringResource(R.string.tasks_details_comment_hint)) },
                enabled = !isSending,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.weight(1f),
            )
            if (isSending) {
                SmallProgressIndicator(Modifier.padding(Dimens.SmallPadding))
            } else {
                IconButton(onClick = onSend, enabled = draft.isNotBlank()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.tasks_details_send_comment),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: TaskComment) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
        AvatarImageView(
            imageSource = ImageSource.Empty,
            name = comment.author,
            modifier = Modifier.size(32.dp),
        )
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
                Text(
                    text = comment.author,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = formatDateTime(comment.createdAtMillis),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            Text(text = comment.body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DetailsCard(
    titleRes: Int,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.MediumPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    labelRes: Int,
    value: String?,
) {
    if (value.isNullOrBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(Dimens.MediumIconSize),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@ScreenPreview
@Composable
private fun TaskDetailsPreview() = PreviewScreenContent {
    val today = LocalDate.of(2026, 10, 15)
    TaskDetailsContent(
        details = TaskDetails(
            task = Task.Default(
                id = Id("10001"),
                key = "PROJ-1",
                title = "Fix login bug on the sign-in screen",
                status = TaskStatus("In Progress"),
                assignee = "Olha O",
                url = "https://example.atlassian.net/browse/PROJ-1",
                priority = TaskPriority.HIGH,
                dueDate = today.minusDays(1),
            ),
            description = "Login fails with a 500 when the password contains a '+'.",
            reporter = "Bob",
            createdAtMillis = 1_791_968_400_000L,
            chatId = Id("!room:localhost"),
            transitions = listOf(
                TaskTransition("11", "Back to To Do", TaskStatus("To Do")),
                TaskTransition("31", "Done", TaskStatus("Done")),
            ),
            comments = listOf(TaskComment("1", "Bob", "Seen it on Android too.", 1_791_968_400_000L)),
        ),
        ui = UiState(),
        today = today,
    )
}
