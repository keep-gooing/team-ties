package com.oleshchuk.teamties.feature.chats.presentation.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.feature.chats.presentation.R
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import kotlinx.coroutines.delay
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuickTaskDialog(
    initialDraft: TaskDraft,
    findSimilar: suspend (String) -> List<Task>,
    onConfirm: (TaskDraft) -> Unit,
    onDismiss: () -> Unit,
    today: LocalDate = LocalDate.now(),
) {
    val parser = remember { TaskDraftParser() }
    var text by remember { mutableStateOf(initialDraft.summary) }
    var priority by remember { mutableStateOf(initialDraft.priority) }
    var dueDate by remember { mutableStateOf(initialDraft.dueDate) }
    var similar by remember { mutableStateOf(emptyList<Task>()) }

    LaunchedEffect(text) {
        delay(SimilarDebounceMillis)
        similar = runCatching { findSimilar(parser.parse(text, today).summary) }.getOrDefault(emptyList())
    }

    val quickDates = listOf(
        today to R.string.chats_task_due_today,
        today.plusDays(1) to R.string.chats_task_due_tomorrow,
        today.plusWeeks(1) to R.string.chats_task_due_week,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.chats_create_task)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { value ->
                        text = value
                        val parsed = parser.parse(value, today)
                        parsed.priority?.let { priority = it }
                        parsed.dueDate?.let { dueDate = it }
                    },
                    label = { Text(stringResource(R.string.chats_create_task_summary)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriorityChoices.forEach { (value, labelRes) ->
                        FilterChip(
                            selected = priority == value,
                            onClick = { priority = if (priority == value) null else value },
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickDates.forEach { (date, labelRes) ->
                        FilterChip(
                            selected = dueDate == date,
                            onClick = { dueDate = if (dueDate == date) null else date },
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
                if (similar.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.chats_task_similar),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    similar.forEach { task ->
                        Text(
                            text = "${task.key} · ${task.title}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.chats_create_task_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        },
        confirmButton = {
            val summary = parser.parse(text, today).summary
            TextButton(
                onClick = {
                    onConfirm(
                        initialDraft.copy(
                            summary = summary,
                            priority = priority,
                            dueDate = dueDate,
                        )
                    )
                },
                enabled = summary.isNotBlank(),
            ) {
                Text(stringResource(R.string.chats_create_task_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.chats_create_task_cancel)) }
        },
    )
}

private val PriorityChoices = listOf(
    TaskPriority.HIGHEST to R.string.chats_task_priority_highest,
    TaskPriority.HIGH to R.string.chats_task_priority_high,
    TaskPriority.MEDIUM to R.string.chats_task_priority_medium,
    TaskPriority.LOW to R.string.chats_task_priority_low,
)

private const val SimilarDebounceMillis = 400L
