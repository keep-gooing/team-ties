package com.oleshchuk.teamties.feature.tasks.presentation.create

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ProgressButton
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.presentation.R
import com.oleshchuk.teamties.feature.tasks.presentation.components.PriorityIcon
import com.oleshchuk.teamties.feature.tasks.presentation.components.ShortDate
import com.oleshchuk.teamties.feature.tasks.presentation.components.label
import com.oleshchuk.teamties.feature.tasks.presentation.create.CreateTaskViewModel.State
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

fun ScreenScope.createTaskScreen() {
    val viewModel: CreateTaskViewModel = viewModel()
    toolbar {
        titleRes = R.string.tasks_create_title
    }
    content {
        val state by viewModel.stateFlow.collectAsState()
        CreateTaskContent(
            state = state,
            today = LocalDate.now(),
            onSummaryChange = viewModel::onSummaryChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onPriorityChange = viewModel::onPriorityChange,
            onDueDateChange = viewModel::onDueDateChange,
            onCreate = viewModel::create,
            onOpenTask = viewModel::openTask,
            onOpenCreated = viewModel::openCreated,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CreateTaskContent(
    state: State,
    today: LocalDate,
    onSummaryChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onPriorityChange: (TaskPriority?) -> Unit = {},
    onDueDateChange: (LocalDate?) -> Unit = {},
    onCreate: () -> Unit = {},
    onOpenTask: (String) -> Unit = {},
    onOpenCreated: () -> Unit = {},
) {
    val created = state.created
    if (created != null) {
        CreatedResult(created = created, onOpen = onOpenCreated)
        return
    }
    var showDatePicker by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.MediumPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
    ) {
        OutlinedTextField(
            value = state.summary,
            onValueChange = onSummaryChange,
            label = { Text(stringResource(R.string.tasks_create_summary)) },
            isError = state.showSummaryError,
            supportingText = if (state.showSummaryError) {
                { Text(stringResource(R.string.tasks_create_summary_required)) }
            } else {
                null
            },
            enabled = !state.isCreating,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.description,
            onValueChange = onDescriptionChange,
            label = { Text(stringResource(R.string.tasks_create_description)) },
            enabled = !state.isCreating,
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle(R.string.tasks_create_priority)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
            CreatablePriorities.forEach { priority ->
                FilterChip(
                    selected = state.priority == priority,
                    onClick = { onPriorityChange(if (state.priority == priority) null else priority) },
                    enabled = !state.isCreating,
                    leadingIcon = { PriorityIcon(priority) },
                    label = { Text(priority.label()) },
                )
            }
        }

        SectionTitle(R.string.tasks_create_due_date)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
            val quickDates = listOf(
                null to R.string.tasks_due_none,
                today to R.string.tasks_due_quick_today,
                today.plusDays(1) to R.string.tasks_due_quick_tomorrow,
                today.plusWeeks(1) to R.string.tasks_due_quick_next_week,
            )
            quickDates.forEach { (date, labelRes) ->
                FilterChip(
                    selected = state.dueDate == date,
                    onClick = { onDueDateChange(date) },
                    enabled = !state.isCreating,
                    label = { Text(stringResource(labelRes)) },
                )
            }
            val isCustom = state.dueDate != null && quickDates.none { it.first == state.dueDate }
            FilterChip(
                selected = isCustom,
                onClick = { showDatePicker = true },
                enabled = !state.isCreating,
                leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                label = {
                    Text(
                        if (isCustom) {
                            ShortDate.format(state.dueDate)
                        } else {
                            stringResource(R.string.tasks_due_quick_pick)
                        }
                    )
                },
            )
        }

        if (state.hasDetectedValues) {
            Text(
                text = stringResource(R.string.tasks_create_detected),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (state.similar.isNotEmpty()) {
            SimilarTasks(state.similar, onOpenTask)
        }

        Text(
            text = stringResource(R.string.tasks_create_smart_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
        )
        Text(
            text = stringResource(R.string.tasks_create_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
        )

        ProgressButton(
            isInProgress = state.isCreating,
            text = stringResource(R.string.tasks_create_action),
            onClick = onCreate,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    if (showDatePicker) {
        DueDatePickerDialog(
            initial = state.dueDate ?: today,
            today = today,
            onPick = {
                onDueDateChange(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun SimilarTasks(tasks: List<Task>, onOpenTask: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
        SectionTitle(R.string.tasks_create_similar)
        tasks.forEach { task ->
            Text(
                text = "${task.key} · ${task.title}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTask(task.key) }
                    .padding(vertical = Dimens.SmallPadding),
            )
        }
    }
}

@Composable
private fun CreatedResult(created: TaskCreation, onOpen: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.MediumPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
    ) {
        Text(
            text = stringResource(R.string.tasks_create_done, created.task.key),
            style = MaterialTheme.typography.titleLarge,
        )
        created.warnings.forEach { warning ->
            Text(
                text = stringResource(
                    when (warning) {
                        TaskCreation.Warning.EXTRAS_DROPPED -> R.string.tasks_create_warning_extras
                        TaskCreation.Warning.CHAT_SYNC_UNAVAILABLE -> R.string.tasks_create_warning_sync
                        TaskCreation.Warning.STATUS_NOT_APPLIED -> R.string.tasks_create_warning_status
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.tasks_create_open))
        }
    }
}

private val CreatablePriorities = listOf(
    TaskPriority.HIGHEST, TaskPriority.HIGH, TaskPriority.MEDIUM, TaskPriority.LOW,
)

@Composable
private fun SectionTitle(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDatePickerDialog(
    initial: LocalDate,
    today: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val todayMillis = today.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayMillis
            override fun isSelectableYear(year: Int) = year >= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis
                        ?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                        ?.let(onPick)
                        ?: onDismiss()
                },
            ) { Text(stringResource(android.R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@ScreenPreview
@Composable
private fun CreateTaskPreview() = PreviewScreenContent {
    CreateTaskContent(
        state = State(summary = "Prepare the sprint demo", manualPriority = TaskPriority.HIGH, priorityEdited = true),
        today = LocalDate.of(2026, 10, 15),
    )
}
