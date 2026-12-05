@file:OptIn(ExperimentalCoroutinesApi::class)

package com.oleshchuk.teamties.feature.tasks.demo

import com.oleshchuk.teamties.core.demo.DemoRoomBot
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.NewTask
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DemoTasksRepositoryTest {

    private val dispatcher = StandardTestDispatcher()
    private val previousLocale = Locale.getDefault()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        Locale.setDefault(previousLocale)
    }

    private fun test(language: String, block: suspend TestScope.() -> Unit) {
        Locale.setDefault(Locale.forLanguageTag(language))
        runTest(dispatcher) { block() }
    }

    private val posts = mutableListOf<Pair<String, String>>()
    private val bot = object : DemoRoomBot {
        override fun post(roomId: String, text: String) {
            posts += roomId to text
        }
    }

    @Test
    fun `GIVEN english locale WHEN tasks loaded THEN seed and details are returned`() = test("en") {
        val repository = DemoTasksRepository(bot)

        val tasks = repository.getMyTasks().filterIsInstance<Container.Success<List<Task>>>().first().value
        val details = repository.getTaskDetails("PROJ-1")

        assertEquals(listOf("PROJ-1", "PROJ-2", "PROJ-3"), tasks.map { it.key })
        assertEquals(listOf(TaskStatus.TO_DO, TaskStatus.DONE), details.transitions.map { it.name })
        assertTrue(details.comments.isNotEmpty())
        assertNull(details.chatId)
        assertTrue(repository.getTaskDetails("PROJ-3").comments.isEmpty())
    }

    @Test
    fun `GIVEN task created from chat WHEN status changed THEN bot posts notices`() = test("en") {
        val repository = DemoTasksRepository(bot)
        val flow = repository.getMyTasks()
        flow.filterIsInstance<Container.Success<List<Task>>>().first()

        val creation = repository.createTask(
            NewTask(
                summary = "Ship it",
                description = "Details",
                priority = TaskPriority.HIGHEST,
                dueDate = LocalDate.of(2026, 12, 31),
                chatId = Id("room"),
            )
        )
        val key = creation.task.key
        val updated = repository.changeStatus(key, TaskStatus.IN_PROGRESS)
        val details = repository.getTaskDetails(key)
        val comment = repository.addComment(key, "Looks good")

        assertEquals("PROJ-4", key)
        assertEquals(TaskStatus(TaskStatus.IN_PROGRESS), updated.status)
        assertEquals(Id("room"), details.chatId)
        assertEquals("Olha O", comment.author)
        assertEquals(listOf(comment), repository.getTaskDetails(key).comments)
        assertEquals(2, posts.size)
        assertTrue(posts[0].second.contains("Ship it") && posts[0].second.contains("due 2026-12-31"))
        assertTrue(posts[1].second.contains("To Do → In Progress"))
        val tasks = flow.filterIsInstance<Container.Success<List<Task>>>().first().value
        assertEquals(key, tasks.first().key)
    }

    @Test
    fun `GIVEN task without chat WHEN created and moved THEN nothing is posted`() = test("en") {
        val repository = DemoTasksRepository(bot)

        val task = repository.createTask(NewTask(summary = "Quiet", status = TaskStatus(TaskStatus.DONE))).task
        repository.changeStatus("PROJ-2", TaskStatus.DONE)

        assertEquals(TaskStatus(TaskStatus.DONE), task.status)
        assertTrue(posts.isEmpty())
    }

    @Test
    fun `GIVEN ukrainian locale WHEN tasks change THEN notices use ukrainian names`() = test("uk") {
        val repository = DemoTasksRepository(bot)
        val names = mutableListOf<String>()

        TaskPriority.entries.forEachIndexed { index, priority ->
            val status = listOf(TaskStatus.TO_DO, TaskStatus.IN_PROGRESS, TaskStatus.DONE, "Blocked")[index % 4]
            repository.createTask(
                NewTask(
                    summary = "Задача $index",
                    priority = priority,
                    dueDate = LocalDate.of(2026, 12, 1 + index),
                    chatId = Id("room"),
                    status = TaskStatus(status),
                )
            )
            names += posts.last().second
        }
        repository.changeStatus("PROJ-4", TaskStatus.DONE)
        val comment = repository.addComment("PROJ-1", "Коментар")

        assertTrue(names[0].contains("Найвищий") && names[0].contains("До виконання"))
        assertTrue(names[1].contains("Високий") && names[1].contains("У роботі"))
        assertTrue(names[2].contains("Середній") && names[2].contains("Виконано"))
        assertTrue(names[3].contains("Низький") && names[3].contains("Blocked"))
        assertTrue(names[4].contains("Найнижчий") && names[4].contains("до 2026-12-05"))
        assertTrue(posts.last().second.contains("До виконання → Виконано"))
        assertEquals("Ольга О.", comment.author)
        assertEquals("Боб", repository.getTaskDetails("PROJ-1").comments.first().author)
    }

    @Test
    fun `GIVEN english priorities WHEN notices built THEN jira names are used`() = test("en") {
        val repository = DemoTasksRepository(bot)

        repository.createTask(NewTask(summary = "P", priority = TaskPriority.LOWEST, chatId = Id("r")))

        assertTrue(posts.single().second.contains(TaskPriority.LOWEST.jiraName))
    }

}
