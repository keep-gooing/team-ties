package com.oleshchuk.teamties.feature.tasks.demo

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskComment
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskCreation
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskDetails
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskTransition
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoTasksRepository @Inject constructor() : TasksRepository {

    private val today = LocalDate.now()
    private var tasks: List<Task> = listOf(
        Task.Default(
            id = Id("10001"),
            key = "PROJ-1",
            title = "Fix login bug on the sign-in screen",
            status = TaskStatus("In Progress"),
            assignee = "Olha O",
            url = "https://example.atlassian.net/browse/PROJ-1",
            priority = TaskPriority.HIGH,
            dueDate = today.minusDays(1),
        ),
        Task.Default(
            id = Id("10002"),
            key = "PROJ-2",
            title = "Write unit tests for the tasks feature",
            status = TaskStatus("To Do"),
            assignee = "Olha O",
            url = "https://example.atlassian.net/browse/PROJ-2",
            priority = TaskPriority.MEDIUM,
            dueDate = today.plusDays(1),
        ),
        Task.Default(
            id = Id("10003"),
            key = "PROJ-3",
            title = "Prepare release notes for v1.0",
            status = TaskStatus("Done"),
            assignee = "Olha O",
            url = "https://example.atlassian.net/browse/PROJ-3",
            priority = TaskPriority.LOW,
        ),
    )
    private val descriptions = ConcurrentHashMap(
        mapOf("PROJ-1" to "Login fails with a 500 when the password contains a '+'.\nReproduced on staging.")
    )
    private val comments = ConcurrentHashMap<String, List<TaskComment>>(
        mapOf("PROJ-1" to listOf(TaskComment("1", "Bob", "Seen it on Android too.", System.currentTimeMillis() - 3_600_000)))
    )

    private val subject = ReloadableSource<List<Task>> {
        delay(1000)
        emit(tasks)
    }

    override fun getMyTasks(): ListContainerFlow<Task> {
        return subject.listen()
    }

    override suspend fun getTaskDetails(taskKey: String): TaskDetails {
        delay(400)
        val task = tasks.first { it.key == taskKey }
        return TaskDetails(
            task = task,
            description = descriptions[taskKey],
            reporter = "Olha O",
            createdAtMillis = System.currentTimeMillis() - 86_400_000,
            chatId = null,
            transitions = DemoStatuses
                .filterNot { it.equals(task.status.name, ignoreCase = true) }
                .map { TaskTransition(id = it, name = it, targetStatus = TaskStatus(it)) },
            comments = comments[taskKey].orEmpty(),
        )
    }

    override suspend fun createTask(newTask: NewTask): TaskCreation {
        delay(500)
        val key = "PROJ-${tasks.size + 1}"
        val task = Task.Default(
            id = Id("DEMO-${System.currentTimeMillis()}"),
            key = key,
            title = newTask.summary,
            status = TaskStatus("To Do"),
            assignee = "Olha O",
            url = "https://example.atlassian.net/browse/$key",
            priority = newTask.priority,
            dueDate = newTask.dueDate,
        )
        newTask.description?.let { descriptions[key] = it }
        tasks = listOf(task) + tasks
        subject.updateIfSuccess { tasks }
        return TaskCreation(task)
    }

    override suspend fun changeStatus(taskKey: String, targetStatus: String): Task {
        delay(500)
        tasks = tasks.map { task ->
            if (task.key == taskKey) (task as Task.Default).copy(status = TaskStatus(targetStatus)) else task
        }
        subject.updateIfSuccess { tasks }
        return tasks.first { it.key == taskKey }
    }

    override suspend fun addComment(taskKey: String, body: String): TaskComment {
        delay(300)
        val comment = TaskComment(
            id = System.currentTimeMillis().toString(),
            author = "Olha O",
            body = body,
            createdAtMillis = System.currentTimeMillis(),
        )
        comments.merge(taskKey, listOf(comment)) { old, new -> old + new }
        return comment
    }

    private companion object {
        val DemoStatuses = listOf(TaskStatus.TO_DO, TaskStatus.IN_PROGRESS, TaskStatus.DONE)
    }

}
