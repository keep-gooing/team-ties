package com.oleshchuk.teamties.navigation.base.effects

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

class EffectHost<T : Any> {

    private val target = MutableStateFlow<T?>(null)
    private val pendingCommands = ArrayDeque<(T) -> Unit>()
    private val lock = Any()

    fun attach(implementation: T) {
        val commands = synchronized(lock) {
            target.value = implementation
            pendingCommands.toList().also { pendingCommands.clear() }
        }
        commands.forEach { it(implementation) }
    }

    fun detach(implementation: T) {
        synchronized(lock) {
            if (target.value === implementation) target.value = null
        }
    }

    fun execute(command: (T) -> Unit) {
        val implementation = synchronized(lock) {
            target.value ?: run {
                pendingCommands.addLast(command)
                null
            }
        }
        implementation?.let(command)
    }

    suspend fun <R> call(command: suspend (T) -> R): R {
        return command(target.filterNotNull().first())
    }

}
