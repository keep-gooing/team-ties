package com.oleshchuk.teamties.feature.tasks.domain.drafts

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskSimilarityTest {

    private fun task(key: String, title: String, status: String = "To Do") =
        Task.Default(Id(key), key, title, TaskStatus(status))

    private val tasks = listOf(
        task("P-1", "Fix login bug on the sign-in screen"),
        task("P-2", "Write unit tests for the tasks feature"),
        task("P-3", "Fix login crash", status = "Done"),
    )

    @Test
    fun `finds open task with overlapping words`() {
        val result = TaskSimilarity.findSimilar("login bug fix", tasks)

        assertEquals(listOf("P-1"), result.map { it.key })
    }

    @Test
    fun `ignores done tasks`() {
        val result = TaskSimilarity.findSimilar("fix login crash", tasks)

        assertTrue(result.none { it.key == "P-3" })
    }

    @Test
    fun `matches different word endings`() {
        val result = TaskSimilarity.findSimilar("Написати тести для фічі", listOf(task("P-9", "Написання тестів для фічі")))

        assertEquals(listOf("P-9"), result.map { it.key })
    }

    @Test
    fun `short queries and unrelated text give nothing`() {
        assertTrue(TaskSimilarity.findSimilar("login", tasks).isEmpty())
        assertTrue(TaskSimilarity.findSimilar("buy milk and bread", tasks).isEmpty())
    }
}
