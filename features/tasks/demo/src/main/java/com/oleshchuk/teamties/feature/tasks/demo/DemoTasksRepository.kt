package com.oleshchuk.teamties.feature.tasks.demo

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoTasksRepository @Inject constructor() : TasksRepository {

    private val subject = ReloadableSource<List<Task>> {
        delay(1000)
        emit(
            listOf(
                Task.Default(
                    id = Id("10001"),
                    key = "PROJ-1",
                    title = "Fix login bug on the sign-in screen",
                    status = TaskStatus("In Progress"),
                    assignee = "Olha O",
                    url = "https://example.atlassian.net/browse/PROJ-1",
                ),
                Task.Default(
                    id = Id("10002"),
                    key = "PROJ-2",
                    title = "Write unit tests for the tasks feature",
                    status = TaskStatus("To Do"),
                    assignee = null,
                    url = "https://example.atlassian.net/browse/PROJ-2",
                ),
                Task.Default(
                    id = Id("10003"),
                    key = "PROJ-3",
                    title = "Prepare release notes for v1.0",
                    status = TaskStatus("Done"),
                    assignee = "Bob",
                    url = "https://example.atlassian.net/browse/PROJ-3",
                ),
            )
        )
    }

    override fun getMyTasks(): ListContainerFlow<Task> {
        return subject.listen()
    }

    override suspend fun createTask(roomId: String, summary: String, description: String?): Task {
        delay(500)
        val task = Task.Default(
            id = Id("DEMO-${System.currentTimeMillis()}"),
            key = "DEMO-${(100..999).random()}",
            title = summary,
            status = TaskStatus("To Do"),
            assignee = "You",
            url = "https://example.atlassian.net/browse/DEMO",
        )
        subject.updateIfSuccess { listOf(task) + it }
        return task
    }

    override suspend fun changeStatus(taskKey: String, targetStatus: String): Task {
        delay(500)
        var updated: Task? = null
        subject.updateIfSuccess { tasks ->
            tasks.map { task ->
                if (task.key == taskKey) {
                    Task.Default(
                        id = task.id, key = task.key, title = task.title,
                        status = TaskStatus(targetStatus), assignee = task.assignee,
                        url = task.url, updatedAt = task.updatedAt,
                    ).also { updated = it }
                } else {
                    task
                }
            }
        }
        return updated ?: Task.Default(Id(taskKey), taskKey, taskKey, TaskStatus(targetStatus))
    }

}
