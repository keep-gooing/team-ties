package com.oleshchuk.teamties.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.presentation.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
internal fun StatusChip(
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
            text = statusLabel(status.name),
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
internal fun statusLabel(name: String): String = when {
    name.equals(TaskStatus.TO_DO, ignoreCase = true) -> stringResource(R.string.tasks_filter_todo)
    name.equals(TaskStatus.IN_PROGRESS, ignoreCase = true) -> stringResource(R.string.tasks_filter_in_progress)
    name.equals(TaskStatus.DONE, ignoreCase = true) -> stringResource(R.string.tasks_filter_done)
    else -> name
}

@Composable
internal fun TaskStatus.Category.chipColors(): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        TaskStatus.Category.DONE -> scheme.secondaryContainer to scheme.onSecondaryContainer
        TaskStatus.Category.IN_PROGRESS -> scheme.primaryContainer to scheme.onPrimaryContainer
        TaskStatus.Category.TODO -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        TaskStatus.Category.UNKNOWN -> scheme.surfaceVariant to scheme.onSurfaceVariant
    }
}

@Composable
internal fun PriorityIcon(
    priority: TaskPriority,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = priority.icon(),
        contentDescription = stringResource(R.string.tasks_priority_content_description, priority.label()),
        tint = priority.color(),
        modifier = modifier.size(18.dp),
    )
}

internal fun TaskPriority.icon(): ImageVector = when (this) {
    TaskPriority.HIGHEST -> Icons.Default.KeyboardDoubleArrowUp
    TaskPriority.HIGH -> Icons.Default.KeyboardArrowUp
    TaskPriority.MEDIUM -> Icons.Default.DragHandle
    TaskPriority.LOW -> Icons.Default.KeyboardArrowDown
    TaskPriority.LOWEST -> Icons.Default.KeyboardDoubleArrowDown
}

@Composable
internal fun TaskPriority.color(): Color = when (this) {
    TaskPriority.HIGHEST, TaskPriority.HIGH -> MaterialTheme.colorScheme.error
    TaskPriority.MEDIUM -> MaterialTheme.colorScheme.tertiary
    TaskPriority.LOW, TaskPriority.LOWEST -> MaterialTheme.colorScheme.primary
}

@Composable
internal fun TaskPriority.label(): String = stringResource(
    when (this) {
        TaskPriority.HIGHEST -> R.string.tasks_priority_highest
        TaskPriority.HIGH -> R.string.tasks_priority_high
        TaskPriority.MEDIUM -> R.string.tasks_priority_medium
        TaskPriority.LOW -> R.string.tasks_priority_low
        TaskPriority.LOWEST -> R.string.tasks_priority_lowest
    }
)

@Composable
internal fun DueDateLabel(
    task: Task,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    val due = task.dueDate ?: return
    val overdue = task.isOverdue(today)
    val color = when {
        overdue -> MaterialTheme.colorScheme.error
        due == today && task.status.category != TaskStatus.Category.DONE -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = dueDateText(due, today, overdue),
            style = MaterialTheme.typography.labelMedium,
            color = color,
        )
    }
}

@Composable
internal fun dueDateText(due: LocalDate, today: LocalDate, overdue: Boolean = false): String = when {
    overdue -> stringResource(R.string.tasks_due_overdue, ShortDate.format(due))
    due == today -> stringResource(R.string.tasks_due_today)
    due == today.plusDays(1) -> stringResource(R.string.tasks_due_tomorrow)
    else -> stringResource(R.string.tasks_due_on, ShortDate.format(due))
}

internal val ShortDate: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("d MMM", java.util.Locale.getDefault())
