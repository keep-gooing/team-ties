package com.oleshchuk.teamties.feature.tasks.demo

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.demo.DemoLanguage
import com.oleshchuk.teamties.core.demo.DemoRoomBot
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
internal class DemoTasksRepository @Inject constructor(
    private val bot: DemoRoomBot,
) : TasksRepository {

    private val today = LocalDate.now()
    private val tasksByLanguage = ConcurrentHashMap<String, List<Task>>()
    private val descriptionsByLanguage = ConcurrentHashMap<String, ConcurrentHashMap<String, String>>()
    private val commentsByLanguage = ConcurrentHashMap<String, ConcurrentHashMap<String, List<TaskComment>>>()

    private var tasks: List<Task>
        get() = tasksByLanguage.getOrPut(DemoLanguage.code) { seedTasks() }
        set(value) {
            tasksByLanguage[DemoLanguage.code] = value
        }

    private val descriptions: ConcurrentHashMap<String, String>
        get() = descriptionsByLanguage.getOrPut(DemoLanguage.code) {
            ConcurrentHashMap(
                mapOf(
                    "PROJ-1" to DemoLanguage.pick(
                        "Login fails with a 500 when the password contains a '+'.\nReproduced on staging.",
                        "Вхід падає з помилкою 500, якщо пароль містить «+».\nВідтворено на стейджингу.",
                    )
                )
            )
        }

    private val comments: ConcurrentHashMap<String, List<TaskComment>>
        get() = commentsByLanguage.getOrPut(DemoLanguage.code) {
            ConcurrentHashMap(
                mapOf(
                    "PROJ-1" to listOf(
                        TaskComment(
                            "1",
                            DemoLanguage.pick("Bob", "Боб"),
                            DemoLanguage.pick("Seen it on Android too.", "На Android теж таке бачив."),
                            System.currentTimeMillis() - 3_600_000,
                        )
                    )
                )
            )
        }

    private val me: String get() = DemoLanguage.pick("Olha O", "Ольга О.")

    private fun seedTasks(): List<Task> = listOf(
        Task.Default(
            id = Id("10001"),
            key = "PROJ-1",
            title = DemoLanguage.pick("Fix login bug on the sign-in screen", "Виправити баг входу на екрані авторизації"),
            status = TaskStatus("In Progress"),
            assignee = me,
            url = "https://example.atlassian.net/browse/PROJ-1",
            priority = TaskPriority.HIGH,
            dueDate = today.minusDays(1),
        ),
        Task.Default(
            id = Id("10002"),
            key = "PROJ-2",
            title = DemoLanguage.pick("Write unit tests for the tasks feature", "Написати юніт-тести для модуля задач"),
            status = TaskStatus("To Do"),
            assignee = me,
            url = "https://example.atlassian.net/browse/PROJ-2",
            priority = TaskPriority.MEDIUM,
            dueDate = today.plusDays(1),
        ),
        Task.Default(
            id = Id("10003"),
            key = "PROJ-3",
            title = DemoLanguage.pick("Prepare release notes for v1.0", "Підготувати нотатки до релізу v1.0"),
            status = TaskStatus("Done"),
            assignee = me,
            url = "https://example.atlassian.net/browse/PROJ-3",
            priority = TaskPriority.LOW,
        ),
    )

    private val rooms = ConcurrentHashMap<String, String>()
    private val createdAt = ConcurrentHashMap<String, Long>()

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
            reporter = me,
            createdAtMillis = createdAt[taskKey] ?: (System.currentTimeMillis() - 86_400_000),
            chatId = rooms[taskKey]?.let(::Id),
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
            status = newTask.status ?: TaskStatus(TaskStatus.TO_DO),
            assignee = me.takeIf { newTask.assignToMe },
            url = "https://example.atlassian.net/browse/$key",
            priority = newTask.priority,
            dueDate = newTask.dueDate,
        )
        newTask.description?.let { descriptions[key] = it }
        createdAt[key] = System.currentTimeMillis()
        tasks = listOf(task) + tasks
        subject.updateIfSuccess { tasks }
        newTask.chatId?.let { chatId ->
            rooms[key] = chatId.value
            bot.post(chatId.value, createdNotice(task))
        }
        return TaskCreation(task)
    }

    override suspend fun changeStatus(taskKey: String, targetStatus: String): Task {
        delay(500)
        val previous = tasks.firstOrNull { it.key == taskKey }?.status?.name
        tasks = tasks.map { task ->
            if (task.key == taskKey) (task as Task.Default).copy(status = TaskStatus(targetStatus)) else task
        }
        subject.updateIfSuccess { tasks }
        val updated = tasks.first { it.key == taskKey }
        rooms[taskKey]?.let { roomId ->
            val from = previous?.let { "${statusName(it)} → " }.orEmpty()
            bot.post(roomId, "🔔 ${updated.key}: $from${statusName(updated.status.name)}\n${updated.url}")
        }
        return updated
    }

    override suspend fun addComment(taskKey: String, body: String): TaskComment {
        delay(300)
        val comment = TaskComment(
            id = System.currentTimeMillis().toString(),
            author = me,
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

private fun createdNotice(task: Task): String = buildString {
    append("✅ ").append(task.key).append(" — ").append(task.title)
    val details = listOfNotNull(
        statusName(task.status.name),
        task.priority?.let(::priorityName),
        task.dueDate?.let { DemoLanguage.pick("due $it", "до $it") },
    )
    append('\n').append(details.joinToString(" · "))
    append('\n').append(task.url)
}

private fun statusName(name: String): String {
    if (!DemoLanguage.isUkrainian) return name
    return when (name) {
        TaskStatus.TO_DO -> "До виконання"
        TaskStatus.IN_PROGRESS -> "У роботі"
        TaskStatus.DONE -> "Виконано"
        else -> name
    }
}

private fun priorityName(priority: TaskPriority): String {
    if (!DemoLanguage.isUkrainian) return priority.jiraName
    return when (priority) {
        TaskPriority.HIGHEST -> "Найвищий"
        TaskPriority.HIGH -> "Високий"
        TaskPriority.MEDIUM -> "Середній"
        TaskPriority.LOW -> "Низький"
        TaskPriority.LOWEST -> "Найнижчий"
    }
}
