package com.oleshchuk.teamties.core.essentials.datetime

import java.time.ZonedDateTime

interface DateTimeProvider {

    fun now(): ZonedDateTime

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
