package com.oleshchuk.teamties.feature.tasks.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.presentation.TasksViewModel.State
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Target statuses offered by the status-change menu. */
private val TargetStatuses = listOf("To Do", "In Progress", "Done")

fun ScreenScope.tasksScreen() {
    val viewModel: TasksViewModel = viewModel()
    toolbar {
        titleRes = R.string.tasks_title
    }
    content {
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            enablePullToRefresh = true,
            container = container,
        ) { state ->
            TasksContent(
                state = state,
                onAction = viewModel::executeAction,
            )
        }
    }
}

@Composable
internal fun BoxScope.TasksContent(
    state: State,
    onAction: (TasksAction) -> Unit = {},
) {
    if (state.tasks.isNotEmpty()) {
        TasksList(tasks = state.tasks, onAction = onAction)
    } else {
        EmptyTasks()
    }
}

@Composable
private fun TasksList(
    tasks: ImmutableList<Task>,
    onAction: (TasksAction) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            items = tasks,
            key = { it.id.value },
        ) { task ->
            TaskItem(
                task = task,
                modifier = Modifier.animateItem(),
                onChangeStatus = { status -> onAction(TasksAction.ChangeStatus(task.key, status)) },
            )
        }
    }
}

@Composable
private fun TaskItem(
    task: Task,
    onChangeStatus: (String) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = Dimens.SmallPadding,
                vertical = Dimens.ExtraSmallPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = task.key,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            StatusChip(status = task.status)
            Spacer(Modifier.weight(1f))
            StatusMenu(onChangeStatus = onChangeStatus)
        }
        Text(
            text = task.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = task.assignee ?: stringResource(R.string.tasks_unassigned),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
        )
    }
}

@Composable
private fun StatusMenu(
    onChangeStatus: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.tasks_change_status),
                tint = MaterialTheme.colorScheme.outline,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            TargetStatuses.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status) },
                    onClick = {
                        onChangeStatus(status)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun StatusChip(
    status: TaskStatus,
    modifier: Modifier = Modifier,
) {
    val (container, content) = status.category.chipColors()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.SmallPadding),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = status.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                horizontal = Dimens.SmallPadding,
                vertical = Dimens.TinyPadding,
            ),
        )
    }
}

@Composable
private fun TaskStatus.Category.chipColors(): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        TaskStatus.Category.DONE -> scheme.secondaryContainer to scheme.onSecondaryContainer
        TaskStatus.Category.IN_PROGRESS -> scheme.primaryContainer to scheme.onPrimaryContainer
        TaskStatus.Category.TODO -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        TaskStatus.Category.UNKNOWN -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }
}

@Composable
private fun BoxScope.EmptyTasks() {
    Column(
        modifier = Modifier
            .padding(Dimens.MediumPadding)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.Checklist,
            modifier = Modifier.size(Dimens.MediumImageSize),
            tint = MaterialTheme.colorScheme.outline,
            contentDescription = null,
        )
        Text(
            text = stringResource(R.string.tasks_empty_message),
            textAlign = TextAlign.Center,
        )
    }
}

@ScreenPreview
@Composable
private fun TasksContentPreview() = PreviewScreenContent {
    Box(Modifier.fillMaxSize()) {
        TasksContent(PreviewState)
    }
}

private data object PreviewState : State {
    override val tasks: ImmutableList<Task> = persistentListOf(
        Task.Default(
            id = Id("10001"),
            key = "PROJ-1",
            title = "Fix login bug on the sign-in screen",
            status = TaskStatus("In Progress"),
            assignee = "Olha O",
        ),
        Task.Default(
            id = Id("10002"),
            key = "PROJ-2",
            title = "Write unit tests for the tasks feature",
            status = TaskStatus("To Do"),
            assignee = null,
        ),
        Task.Default(
            id = Id("10003"),
            key = "PROJ-3",
            title = "Release notes for v1.0",
            status = TaskStatus("Done"),
            assignee = "Bob",
        ),
    )
}
