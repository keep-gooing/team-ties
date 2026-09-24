package com.oleshchuk.teamties.core.essentials.errors

import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import java.util.ArrayDeque

class BreadcrumbTrail(
    private val capacity: Int = DEFAULT_CAPACITY,
    private val clock: () -> Long = { DateTimeProvider.currentTimeMillis() },
) {

    private val buffer = ArrayDeque<Breadcrumb>(capacity)

    fun add(category: String, message: String) {
        synchronized(buffer) {
            if (buffer.size == capacity) buffer.removeFirst()
            buffer.addLast(Breadcrumb(clock(), category, message))
        }
    }

    fun snapshot(): List<Breadcrumb> = synchronized(buffer) { buffer.toList() }

    fun clear() = synchronized(buffer) { buffer.clear() }

    companion object {
        const val DEFAULT_CAPACITY = 50
    }
}
