package com.oleshchuk.teamties.feature.chats.presentation.tasks

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.oleshchuk.teamties.feature.chats.presentation.R
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import kotlinx.coroutines.flow.Flow

@Composable
internal fun TaskCreationEffect(events: Flow<TaskCreationEvent>) {
    val context = LocalContext.current
    val resources = LocalResources.current
    LaunchedEffect(events) {
        events.collect { event ->
            val message = when (event) {
                is TaskCreationEvent.Created -> buildString {
                    append(resources.getString(R.string.chats_task_created, event.creation.task.key))
                    event.creation.warnings.forEach { warning ->
                        append('\n').append(
                            resources.getString(
                                when (warning) {
                                    TaskCreation.Warning.EXTRAS_DROPPED -> R.string.chats_task_warning_extras
                                    TaskCreation.Warning.CHAT_SYNC_UNAVAILABLE -> R.string.chats_task_warning_sync
                                }
                            )
                        )
                    }
                }
                TaskCreationEvent.Failed -> resources.getString(R.string.chats_task_failed)
            }
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
}
