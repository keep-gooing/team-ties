package com.oleshchuk.teamties.core.essentials.datetime

import java.time.ZonedDateTime

internal object EmptyDateTimeProvider : DateTimeProvider {
    override fun now(): ZonedDateTime = throw NotImplementedError()
    override fun currentTimeMillis(): Long = throw NotImplementedError()
}
