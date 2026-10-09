package com.oleshchuk.teamties.feature.chats.presentation.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.theme.components.ProgressButton
import com.oleshchuk.teamties.feature.chats.presentation.R
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

data class TaskSource(
    val sender: String,
    val text: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskFromChatSheet(
    initialDraft: TaskDraft,
    parseDraft: (String) -> TaskDraft,
    findSimilar: suspend (String) -> List<Task>,
    onCreate: (TaskDraft) -> Unit,
    onDismiss: () -> Unit,
    source: TaskSource? = null,
    isCreating: Boolean = false,
    onOpenTask: ((String) -> Unit)? = null,
    today: LocalDate = LocalDate.now(),
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var summary by remember { mutableStateOf(initialDraft.summary) }
    var notes by remember { mutableStateOf("") }
    var attachSource by remember { mutableStateOf(source != null) }
    var priority by remember { mutableStateOf(initialDraft.priority) }
    var dueDate by remember { mutableStateOf(initialDraft.dueDate) }
    var status by remember { mutableStateOf(initialDraft.status?.name ?: TaskStatus.TO_DO) }
    var assignToMe by remember { mutableStateOf(initialDraft.assignToMe) }
    var similar by remember { mutableStateOf(emptyList<Task>()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val parsedSummary = parseDraft(summary).summary

    LaunchedEffect(parsedSummary) {
        delay(SimilarDebounceMillis)
        similar = runCatchingCancellable { findSimilar(parsedSummary) }.getOrDefault(emptyList())
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isCreating) onDismiss() },
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Header()

            if (source != null) {
                SourceMessage(source)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isCreating) { attachSource = !attachSource }
                        .padding(horizontal = SheetPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.chats_task_source_attach),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = attachSource,
                        onCheckedChange = { attachSource = it },
                        enabled = !isCreating,
                    )
                }
            }

            OutlinedTextField(
                value = summary,
                onValueChange = { value ->
                    summary = value
                    val parsed = parseDraft(value)
                    parsed.priority?.let { priority = it }
                    parsed.dueDate?.let { dueDate = it }
                },
                label = { Text(stringResource(R.string.chats_create_task_summary)) },
                enabled = !isCreating,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetPadding),
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.chats_create_task_notes)) },
                enabled = !isCreating,
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetPadding),
            )

            SectionTitle(R.string.chats_task_section_priority)
            ChipRow {
                PriorityChoices.forEach { (value, labelRes) ->
                    FilterChip(
                        selected = priority == value,
                        onClick = { priority = if (priority == value) null else value },
                        enabled = !isCreating,
                        leadingIcon = { PriorityDot(value) },
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }

            SectionTitle(R.string.chats_task_section_due)
            ChipRow {
                val quickDates = listOf(
                    null to R.string.chats_task_due_none,
                    today to R.string.chats_task_due_today,
                    today.plusDays(1) to R.string.chats_task_due_tomorrow,
                    today.plusWeeks(1) to R.string.chats_task_due_week,
                )
                quickDates.forEach { (date, labelRes) ->
                    FilterChip(
                        selected = dueDate == date,
                        onClick = { dueDate = date },
                        enabled = !isCreating,
                        label = { Text(stringResource(labelRes)) },
                    )
                }
                val customDate = dueDate?.takeIf { date -> quickDates.none { it.first == date } }
                FilterChip(
                    selected = customDate != null,
                    onClick = { showDatePicker = true },
                    enabled = !isCreating,
                    leadingIcon = { Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = {
                        Text(customDate?.let(ShortDate::format) ?: stringResource(R.string.chats_task_due_pick))
                    },
                )
            }

            SectionTitle(R.string.chats_task_section_status)
            ChipRow {
                StatusChoices.forEach { (value, labelRes) ->
                    FilterChip(
                        selected = status == value,
                        onClick = { status = value },
                        enabled = !isCreating,
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }

            SectionTitle(R.string.chats_task_section_assignee)
            ChipRow {
                FilterChip(
                    selected = assignToMe,
                    onClick = { assignToMe = true },
                    enabled = !isCreating,
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text(stringResource(R.string.chats_task_assignee_me)) },
                )
                FilterChip(
                    selected = !assignToMe,
                    onClick = { assignToMe = false },
                    enabled = !isCreating,
                    leadingIcon = { Icon(Icons.Outlined.PersonOff, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text(stringResource(R.string.chats_task_assignee_none)) },
                )
            }

            if (similar.isNotEmpty()) {
                SimilarTasks(similar, onOpenTask)
            } else {
                Text(
                    text = stringResource(R.string.chats_create_task_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = SheetPadding),
                )
            }

            Spacer(Modifier.height(4.dp))
            ProgressButton(
                isInProgress = isCreating,
                text = stringResource(R.string.chats_create_task_confirm),
                fillWidth = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetPadding),
                onClick = {
                    if (parsedSummary.isBlank()) return@ProgressButton
                    onCreate(
                        initialDraft.copy(
                            summary = parsedSummary,
                            description = composeDescription(notes, initialDraft.description.takeIf { attachSource }),
                            priority = priority,
                            dueDate = dueDate,
                            status = TaskStatus(status),
                            assignToMe = assignToMe,
                        )
                    )
                },
            )
        }
    }

    if (showDatePicker) {
        DueDatePickerDialog(
            initial = dueDate ?: today,
            today = today,
            onPick = {
                dueDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

internal fun composeDescription(notes: String, quote: String?): String? {
    return listOfNotNull(notes.trim().takeIf { it.isNotEmpty() }, quote?.trim()?.takeIf { it.isNotEmpty() })
        .joinToString("\n\n")
        .takeIf { it.isNotEmpty() }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.padding(horizontal = SheetPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.AddTask,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .padding(8.dp)
                .size(24.dp),
        )
        Column {
            Text(
                text = stringResource(R.string.chats_task_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.chats_task_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SourceMessage(source: TaskSource) {
    Row(
        modifier = Modifier
            .padding(horizontal = SheetPadding)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Spacer(
            modifier = Modifier
                .width(3.dp)
                .height(40.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)),
        )
        Column(modifier = Modifier.padding(start = 10.dp)) {
            if (source.sender.isNotBlank()) {
                Text(
                    text = source.sender,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = source.text,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SimilarTasks(tasks: List<Task>, onOpenTask: ((String) -> Unit)?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.chats_task_similar),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = SheetPadding),
        )
        tasks.forEach { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = onOpenTask != null) { onOpenTask?.invoke(task.key) }
                    .padding(horizontal = SheetPadding, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${task.key} · ${task.title}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (onOpenTask != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = SheetPadding, vertical = 0.dp),
    )
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(PaddingValues(horizontal = SheetPadding)),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

@Composable
private fun PriorityDot(priority: TaskPriority) {
    val color = when (priority) {
        TaskPriority.HIGHEST -> Color(0xFFD32F2F)
        TaskPriority.HIGH -> Color(0xFFF57C00)
        TaskPriority.MEDIUM -> Color(0xFFFBC02D)
        TaskPriority.LOW -> Color(0xFF388E3C)
        TaskPriority.LOWEST -> Color(0xFF1976D2)
    }
    Spacer(
        modifier = Modifier
            .size(10.dp)
            .background(color, CircleShape),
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

private val PriorityChoices = listOf(
    TaskPriority.HIGHEST to R.string.chats_task_priority_highest,
    TaskPriority.HIGH to R.string.chats_task_priority_high,
    TaskPriority.MEDIUM to R.string.chats_task_priority_medium,
    TaskPriority.LOW to R.string.chats_task_priority_low,
    TaskPriority.LOWEST to R.string.chats_task_priority_lowest,
)

private val StatusChoices = listOf(
    TaskStatus.TO_DO to R.string.chats_task_status_todo,
    TaskStatus.IN_PROGRESS to R.string.chats_task_status_in_progress,
    TaskStatus.DONE to R.string.chats_task_status_done,
)

private val ShortDate: DateTimeFormatter
    get() = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(java.util.Locale.getDefault())

private val SheetPadding = 20.dp

private const val SimilarDebounceMillis = 400L
