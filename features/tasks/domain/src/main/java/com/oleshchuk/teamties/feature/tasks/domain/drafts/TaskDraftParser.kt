package com.oleshchuk.teamties.feature.tasks.domain.drafts

import com.oleshchuk.teamties.feature.tasks.domain.entities.TaskPriority
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject

class TaskDraftParser @Inject constructor() {

    fun parse(text: String, today: LocalDate): TaskDraft {
        val tokens = text.trim().split(Whitespace).filter { it.isNotEmpty() }
        val removed = BooleanArray(tokens.size)
        var priority: TaskPriority? = null
        var dueDate: LocalDate? = null

        var i = 0
        while (i < tokens.size) {
            val word = tokens[i].normalized()
            val priorityMatch = priorityOf(word)
            if (priority == null && priorityMatch != null) {
                priority = priorityMatch
                removed[i] = true
                i++
                continue
            }
            if (dueDate == null) {
                val match = dateAt(tokens, i, today)
                if (match != null) {
                    dueDate = match.date
                    val start = if (i > 0 && tokens[i - 1].normalized() in Prepositions) i - 1 else i
                    for (k in start until i + match.length) removed[k] = true
                    i += match.length
                    continue
                }
            }
            i++
        }

        val kept = tokens.filterIndexed { index, _ -> !removed[index] }.joinToString(" ").trim()
        val summary = (if (removed.any { it }) kept.trimEnd(*DanglingSeparators) else kept)
            .ifEmpty { text.trim() }
        return TaskDraft(summary = summary, priority = priority, dueDate = dueDate)
    }

    fun fromMessage(text: String, author: String, today: LocalDate): TaskDraft {
        val parsed = parse(text, today)
        val summary = parse(firstSentence(text.trim()), today).summary
        val quote = text.trim()
        val description = buildString {
            if (author.isNotBlank()) append(author).append(": ")
            append('«').append(quote).append('»')
        }
        return parsed.copy(summary = summary, description = description)
    }

    private fun dateAt(tokens: List<String>, index: Int, today: LocalDate): DateMatch? {
        val word = tokens[index].normalized()
        val next = tokens.getOrNull(index + 1)?.normalized()
        val third = tokens.getOrNull(index + 2)?.normalized()
        return when {
            word in Today -> DateMatch(today, 1)
            word in Tomorrow -> DateMatch(today.plusDays(1), 1)
            word in DayAfterTomorrow -> DateMatch(today.plusDays(2), 1)
            word in WeekdayNames -> DateMatch(nextWeekday(WeekdayNames.getValue(word), today), 1)
            (word == "next" && next == "week") || (word in setOf("наступного", "наступний") && next in setOf("тижня", "тиждень")) ->
                DateMatch(today.plusWeeks(1), 2)
            word == "через" && next == "тиждень" -> DateMatch(today.plusWeeks(1), 2)
            word == "in" && next == "week" -> DateMatch(today.plusWeeks(1), 2)
            word == "через" && next?.toLongOrNull() != null && third in DayWords ->
                DateMatch(today.plusDays(next.toLong()), 3)
            word == "in" && next?.toLongOrNull() != null && third in DayWords ->
                DateMatch(today.plusDays(next.toLong()), 3)
            else -> numericDate(word, today)?.let { DateMatch(it, 1) }
        }
    }

    private fun numericDate(word: String, today: LocalDate): LocalDate? {
        IsoDate.matchEntire(word)?.let { m ->
            return runCatching { LocalDate.of(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt()) }
                .getOrNull()?.takeIf { !it.isBefore(today) }
        }
        val m = DotDate.matchEntire(word) ?: return null
        val day = m.groupValues[1].toInt()
        val month = m.groupValues[2].toInt()
        val yearText = m.groupValues[3]
        if (yearText.isNotEmpty()) {
            val year = yearText.toInt().let { if (it < 100) 2000 + it else it }
            return runCatching { LocalDate.of(year, month, day) }.getOrNull()?.takeIf { !it.isBefore(today) }
        }
        val thisYear = runCatching { LocalDate.of(today.year, month, day) }.getOrNull() ?: return null
        return if (thisYear.isBefore(today)) {
            runCatching { LocalDate.of(today.year + 1, month, day) }.getOrNull()
        } else {
            thisYear
        }
    }

    private fun nextWeekday(target: DayOfWeek, today: LocalDate): LocalDate {
        var delta = target.value - today.dayOfWeek.value
        if (delta <= 0) delta += 7
        return today.plusDays(delta.toLong())
    }

    private fun priorityOf(word: String): TaskPriority? = when (word) {
        "!!!", "!highest", "!critical", "!blocker", "!критично", "urgent", "asap", "терміново" -> TaskPriority.HIGHEST
        "!!", "!high", "!важливо", "!високий" -> TaskPriority.HIGH
        "!medium", "!середній" -> TaskPriority.MEDIUM
        "!low", "!низький", "!нізький" -> TaskPriority.LOW
        else -> null
    }

    private fun firstSentence(text: String): String {
        val line = text.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        val end = SentenceEnd.find(line)?.range?.first
        val sentence = if (end != null && end >= MinSentenceLength) line.substring(0, end + 1) else line
        val cleaned = sentence.trimEnd('.', '!', '?', ',', ';', ':', ' ')
        if (cleaned.length <= MaxSummaryLength) return cleaned.ifEmpty { line }
        val cut = cleaned.substring(0, MaxSummaryLength)
        val boundary = cut.lastIndexOf(' ').takeIf { it >= MaxSummaryLength / 2 } ?: cut.length
        return cut.substring(0, boundary).trimEnd(',', ';', ':', ' ') + "…"
    }

    private fun String.normalized(): String = lowercase().trimEnd(',', '.', ';', ':')

    private data class DateMatch(val date: LocalDate, val length: Int)

    private companion object {
        const val MaxSummaryLength = 80
        const val MinSentenceLength = 8
        val Whitespace = Regex("\\s+")
        val DanglingSeparators = charArrayOf(',', ';', ':', '-', '–', '—', ' ')
        val SentenceEnd = Regex("[.!?](\\s|$)")
        val IsoDate = Regex("(\\d{4})-(\\d{2})-(\\d{2})")
        val DotDate = Regex("(\\d{1,2})[./](\\d{1,2})(?:[./](\\d{2,4}))?")
        val Prepositions = setOf("on", "by", "до", "в", "у", "на", "to")
        val Today = setOf("today", "сьогодні", "сьогодня")
        val Tomorrow = setOf("tomorrow", "завтра")
        val DayAfterTomorrow = setOf("післязавтра", "послезавтра")
        val DayWords = setOf("day", "days", "день", "дні", "днів", "дня")
        val WeekdayNames: Map<String, DayOfWeek> = buildMap {
            listOf("monday", "понеділок", "понеділка").forEach { put(it, DayOfWeek.MONDAY) }
            listOf("tuesday", "вівторок", "вівторка").forEach { put(it, DayOfWeek.TUESDAY) }
            listOf("wednesday", "середа", "середу", "середи").forEach { put(it, DayOfWeek.WEDNESDAY) }
            listOf("thursday", "четвер", "четверга").forEach { put(it, DayOfWeek.THURSDAY) }
            listOf("friday", "пʼятниця", "п'ятниця", "пятниця", "пʼятницю", "п'ятницю", "пятницю").forEach { put(it, DayOfWeek.FRIDAY) }
            listOf("saturday", "субота", "суботу").forEach { put(it, DayOfWeek.SATURDAY) }
            listOf("sunday", "неділя", "неділю").forEach { put(it, DayOfWeek.SUNDAY) }
        }
    }

}
