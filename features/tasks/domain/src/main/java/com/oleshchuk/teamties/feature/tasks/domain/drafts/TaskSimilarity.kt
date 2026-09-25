package com.oleshchuk.teamties.feature.tasks.domain.drafts

import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskStatus

object TaskSimilarity {

    fun findSimilar(summary: String, tasks: List<Task>, limit: Int = 3): List<Task> {
        val query = tokens(summary)
        if (query.size < 2) return emptyList()
        return tasks.asSequence()
            .filter { it.status.category != TaskStatus.Category.DONE }
            .map { it to score(query, tokens(it.title)) }
            .filter { it.second >= Threshold }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
            .toList()
    }

    private fun score(query: Set<String>, candidate: Set<String>): Double {
        if (candidate.isEmpty()) return 0.0
        val shared = query.intersect(candidate).size
        if (shared < 2) return 0.0
        return shared.toDouble() / minOf(query.size, candidate.size)
    }

    private fun tokens(text: String): Set<String> =
        Word.findAll(text.lowercase())
            .map { it.value }
            .filter { it.length >= 3 }
            .map { it.take(StemLength) }
            .toSet()

    private const val Threshold = 0.6
    private const val StemLength = 5
    private val Word = Regex("[\\p{L}\\p{N}]+")

}
