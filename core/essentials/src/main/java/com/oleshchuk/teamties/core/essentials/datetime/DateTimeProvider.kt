package com.oleshchuk.teamties.core.essentials.datetime

import java.time.ZonedDateTime

/**
 * A repository for working with date and time.
 */
interface DateTimeProvider {

    /**
     * Get the current system date and time.
     */
    fun now(): ZonedDateTime

    /**
     * Get the current timestamp millis (since 01.01.1970)
     */
    fun currentTimeMillis(): Long

    companion object : DateTimeProvider {
        private var instance: DateTimeProvider = EmptyDateTimeProvider

        override fun now() = instance.now()
        override fun currentTimeMillis() = instance.currentTimeMillis()

        fun set(instance: DateTimeProvider) {
            this.instance = instance
        }
    }

}
