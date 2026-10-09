package com.oleshchuk.teamties.feature.chats.presentation.tasks

import android.content.res.Resources
import android.widget.Toast
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.oleshchuk.teamties.feature.chats.presentation.R
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
internal fun TaskCreationEffect(
    events: Flow<TaskCreationEvent>,
    snackbarHostState: SnackbarHostState? = null,
    onOpenTask: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    LaunchedEffect(events, snackbarHostState) {
        events.collect { event ->
            val message = resources.messageOf(event)
            if (snackbarHostState == null) {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                return@collect
            }
            val taskKey = (event as? TaskCreationEvent.Created)?.creation?.task?.key
            launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = taskKey?.takeIf { onOpenTask != null }?.let { resources.getString(R.string.chats_task_open) },
                    withDismissAction = taskKey == null,
                    duration = SnackbarDuration.Long,
                )
                if (result == SnackbarResult.ActionPerformed && taskKey != null) onOpenTask?.invoke(taskKey)
            }
        }
    }
}

private fun Resources.messageOf(event: TaskCreationEvent): String = when (event) {
    is TaskCreationEvent.Created -> buildString {
        append(getString(R.string.chats_task_created, event.creation.task.key))
        event.creation.warnings.forEach { warning ->
            append('\n').append(
                getString(
                    when (warning) {
                        TaskCreation.Warning.EXTRAS_DROPPED -> R.string.chats_task_warning_extras
                        TaskCreation.Warning.CHAT_SYNC_UNAVAILABLE -> R.string.chats_task_warning_sync
                        TaskCreation.Warning.STATUS_NOT_APPLIED -> R.string.chats_task_warning_status
                    }
                )
            )
        }
    }
    TaskCreationEvent.Failed -> getString(R.string.chats_task_failed)
}
