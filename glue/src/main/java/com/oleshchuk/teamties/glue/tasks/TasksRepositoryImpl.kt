package com.oleshchuk.teamties.glue.tasks

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import com.oleshchuk.teamties.glue.tasks.mappers.toDataNewTask
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainComment
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainTask
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainTaskDetails
import javax.inject.Inject
import javax.inject.Singleton
import com.oleshchuk.teamties.glue.tasks.mappers.mapTasksErrors

@Singleton
internal class TasksRepositoryImpl @Inject constructor(
    private val dataRepository: TasksDataRepository,
    private val chatsDataRepository: ChatsDataRepository,
    private val networkConfig: NetworkConfig,
) : TasksRepository {

    private val subject = ReloadableSource<List<Task>> {
        emit(mapTasksErrors { dataRepository.getMyTasks() }.map { it.toDomainTask() })
    }

    override fun getMyTasks(): ListContainerFlow<Task> {
        return subject.listen()
    }

    override suspend fun getTaskDetails(taskKey: String): TaskDetails {
        val details = mapTasksErrors { dataRepository.getTaskDetails(taskKey) }.toDomainTaskDetails()
        subject.updateIfSuccess { tasks -> tasks.map { if (it.key == taskKey) details.task else it } }
        return details
    }

    override suspend fun createTask(newTask: NewTask): TaskCreation {
        newTask.chatId?.let { chatId ->
            runCatchingCancellable { chatsDataRepository.inviteUser(chatId.value, networkConfig.botUserId) }
                .onFailure { Logger.e(it as? Exception ?: Exception(it), "Bot invite to ${chatId.value} failed") }
        }
        val created = mapTasksErrors { dataRepository.createTask(newTask.toDataNewTask()) }
        val task = created.toDomainTask()
        subject.updateIfSuccess { tasks -> listOf(task) + tasks.filterNot { it.key == task.key } }
        return TaskCreation(task = task, warnings = created.warnings.mapNotNull(::warningOf).toSet())
    }

    private fun warningOf(code: String): TaskCreation.Warning? = when (code) {
        "extras_dropped" -> TaskCreation.Warning.EXTRAS_DROPPED
        "chat_sync_unavailable" -> TaskCreation.Warning.CHAT_SYNC_UNAVAILABLE
        "status_not_applied" -> TaskCreation.Warning.STATUS_NOT_APPLIED
        else -> null
    }

    override suspend fun changeStatus(taskKey: String, targetStatus: String): Task {
        val updated = mapTasksErrors { dataRepository.transitionTask(taskKey, targetStatus) }.toDomainTask()
        subject.updateIfSuccess { tasks -> tasks.map { if (it.key == updated.key) updated else it } }
        return updated
    }

    override suspend fun addComment(taskKey: String, body: String): TaskComment {
        return mapTasksErrors { dataRepository.addComment(taskKey, body) }.toDomainComment()
    }

}
