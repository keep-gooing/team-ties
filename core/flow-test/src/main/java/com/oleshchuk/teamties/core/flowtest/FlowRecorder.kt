package com.oleshchuk.teamties.core.flowtest

import kotlinx.coroutines.Job

sealed interface CollectStatus {
    data object Collecting : CollectStatus
    data object Completed : CollectStatus
    data object Cancelled : CollectStatus
    data class Failed(val exception: Throwable) : CollectStatus
}

class FlowRecorder<T> internal constructor() {

    internal lateinit var job: Job

    private val items = mutableListOf<T>()

    val collectedItems: List<T> get() = items.toList()

    val count: Int get() = items.size

    val hasItems: Boolean get() = items.isNotEmpty()

    val lastItem: T
        get() = if (items.isEmpty()) throw AssertionError("Flow has not emitted any items") else items.last()

    var collectStatus: CollectStatus = CollectStatus.Collecting
        internal set

    fun cancel() = job.cancel()

    internal fun record(item: T) {
        items += item
    }

}
