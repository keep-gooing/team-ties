package com.oleshchuk.teamties.feature.tasks.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.core.theme.components.SmallProgressIndicator
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.presentation.TasksViewModel.State
import com.oleshchuk.teamties.feature.tasks.presentation.components.DueDateLabel
import com.oleshchuk.teamties.feature.tasks.presentation.components.PriorityIcon
import com.oleshchuk.teamties.feature.tasks.presentation.components.StatusChip
import com.oleshchuk.teamties.feature.tasks.presentation.components.statusLabel
import com.oleshchuk.teamties.feature.tasks.presentation.components.chipColors
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.launch
import java.time.LocalDate

private val FabClearance = 88.dp

fun ScreenScope.tasksScreen() {
    val viewModel: TasksViewModel = viewModel()
    toolbar {
        titleRes = R.string.tasks_title
    }
    content {
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        Box(Modifier.fillMaxSize()) {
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
            ExtendedFloatingActionButton(
                onClick = { viewModel.executeAction(TasksAction.CreateTask) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.tasks_new_task)) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(Dimens.MediumPadding),
            )
        }
    }
}

@Composable
internal fun BoxScope.TasksContent(
    state: State,
    onAction: (TasksAction) -> Unit = {},
) {
    if (state.counts.getOrDefault(TaskFilter.ALL, state.tasks.size) == 0) {
        EmptyTasks(R.string.tasks_empty_message)
        return
    }
    Column(Modifier.fillMaxSize()) {
        ProgressHeader(counts = state.counts)
        FilterRow(
            selected = state.filter,
            counts = state.counts,
            onSelect = { onAction(TasksAction.SelectFilter(it)) },
        )
        Box(Modifier.weight(1f)) {
            if (state.tasks.isEmpty()) {
                EmptyTasks(R.string.tasks_empty_filtered)
            } else {
                TasksList(
                    tasks = state.tasks,
                    pendingKeys = state.pendingKeys,
                    statusOptions = state.statusOptions,
                    today = state.today,
                    onAction = onAction,
                )
            }
        }
    }
}

@Composable
private fun ProgressHeader(counts: ImmutableMap<TaskFilter, Int>) {
    val total = counts[TaskFilter.ALL] ?: return
    val done = counts[TaskFilter.DONE] ?: 0
    if (total == 0) return
    Column(
        modifier = Modifier.padding(
            start = Dimens.MediumPadding,
            end = Dimens.MediumPadding,
            top = Dimens.SmallPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
    ) {
        Text(
            text = stringResource(R.string.tasks_progress, done, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
            progress = { done.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun FilterRow(
    selected: TaskFilter,
    counts: ImmutableMap<TaskFilter, Int>,
    onSelect: (TaskFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimens.MediumPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        TaskFilter.entries.forEach { filter ->
            val label = stringResource(filter.labelRes())
            val count = counts[filter]
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(if (count != null) "$label · $count" else label) },
            )
        }
    }
}

private fun TaskFilter.labelRes(): Int = when (this) {
    TaskFilter.ALL -> R.string.tasks_filter_all
    TaskFilter.TODO -> R.string.tasks_filter_todo
    TaskFilter.IN_PROGRESS -> R.string.tasks_filter_in_progress
    TaskFilter.DONE -> R.string.tasks_filter_done
}

@Composable
private fun TasksList(
    tasks: ImmutableList<Task>,
    pendingKeys: ImmutableSet<String>,
    statusOptions: ImmutableMap<String, ImmutableList<String>>,
    today: LocalDate,
    onAction: (TasksAction) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimens.SmallPadding,
            end = Dimens.SmallPadding,
            top = Dimens.SmallPadding,
            bottom = FabClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        items(
            items = tasks,
            key = { it.id.value },
        ) { task ->
            SwipeToAdvance(
                task = task,
                enabled = task.key !in pendingKeys,
                onAdvance = { onAction(TasksAction.AdvanceStatus(task.key)) },
                modifier = Modifier.animateItem(),
            ) {
                TaskItem(
                    task = task,
                    today = today,
                    isPending = task.key in pendingKeys,
                    onClick = { onAction(TasksAction.OpenTask(task.key)) },
                    statusOptions = statusOptions[task.key],
                    onOpenStatusMenu = { onAction(TasksAction.LoadStatusOptions(task.key)) },
                    onChangeStatus = { status -> onAction(TasksAction.ChangeStatus(task.key, status)) },
                )
            }
        }
    }
}

@Composable
private fun SwipeToAdvance(
    task: Task,
    enabled: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val next = task.status.nextStatusName
    val state = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        enableDismissFromStartToEnd = next != null,
        enableDismissFromEndToStart = false,
        gesturesEnabled = enabled && next != null,
        onDismiss = {
            onAdvance()
            scope.launch { state.reset() }
        },
        backgroundContent = {
            if (next == null) return@SwipeToDismissBox
            val (container, content) = TaskStatus(next).category.chipColors()
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(container, RoundedCornerShape(Dimens.MediumPadding))
                    .padding(horizontal = Dimens.MediumPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = content)
                Text(
                    text = next,
                    color = content,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        },
    ) {
        content()
    }
}

@Composable
private fun TaskItem(
    task: Task,
    today: LocalDate,
    isPending: Boolean,
    statusOptions: ImmutableList<String>?,
    onClick: () -> Unit,
    onOpenStatusMenu: () -> Unit,
    onChangeStatus: (String) -> Unit,
) {
    val (stripe, _) = task.status.category.chipColors()
    val isDone = task.status.category == TaskStatus.Category.DONE
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.MediumPadding),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(stripe),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = Dimens.SmallPadding,
                        end = Dimens.SmallPadding,
                        top = Dimens.ExtraSmallPadding,
                        bottom = Dimens.SmallPadding,
                    ),
                verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    task.priority?.let { PriorityIcon(it) }
                    Text(
                        text = task.key,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    StatusChip(status = task.status)
                    Spacer(Modifier.weight(1f))
                    if (isPending) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            SmallProgressIndicator()
                        }
                    } else {
                        StatusMenu(
                            options = statusOptions,
                            onOpen = onOpenStatusMenu,
                            onChangeStatus = onChangeStatus,
                        )
                    }
                }
                Text(
                    text = task.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isDone) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = task.assignee ?: stringResource(R.string.tasks_unassigned),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.weight(1f),
                    )
                    DueDateLabel(task = task, today = today)
                }
            }
        }
    }
}

@Composable
private fun StatusMenu(
    options: ImmutableList<String>?,
    onOpen: () -> Unit,
    onChangeStatus: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = {
            onOpen()
            expanded = true
        }) {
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
            if (options == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.SmallPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    SmallProgressIndicator()
                }
            }
            options?.forEach { status ->
                DropdownMenuItem(
                    text = { Text(statusLabel(status)) },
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
private fun BoxScope.EmptyTasks(messageRes: Int) {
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
            text = stringResource(messageRes),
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
    private val previewToday = LocalDate.of(2026, 10, 15)
    override val today: LocalDate = previewToday
    override val counts = persistentMapOf(
        TaskFilter.ALL to 3, TaskFilter.TODO to 1, TaskFilter.IN_PROGRESS to 1, TaskFilter.DONE to 1,
    )
    override val tasks: ImmutableList<Task> = persistentListOf(
        Task.Default(
            id = Id("10001"),
            key = "PROJ-1",
            title = "Fix login bug on the sign-in screen",
            status = TaskStatus("In Progress"),
            assignee = "Olha O",
            priority = TaskPriority.HIGH,
            dueDate = previewToday.minusDays(1),
        ),
        Task.Default(
            id = Id("10002"),
            key = "PROJ-2",
            title = "Write unit tests for the tasks feature",
            status = TaskStatus("To Do"),
            assignee = null,
            priority = TaskPriority.MEDIUM,
            dueDate = previewToday.plusDays(1),
        ),
        Task.Default(
            id = Id("10003"),
            key = "PROJ-3",
            title = "Release notes for v1.0",
            status = TaskStatus("Done"),
            assignee = "Bob",
            priority = TaskPriority.LOW,
        ),
    )
}
