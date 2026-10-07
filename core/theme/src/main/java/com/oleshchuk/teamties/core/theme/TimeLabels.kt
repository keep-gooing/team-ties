package com.oleshchuk.teamties.core.theme

import java.text.DateFormat
import java.util.Calendar
import java.util.Date

fun formatClockTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(epochMillis))
}

fun formatChatListTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = epochMillis }

    val sameYear = now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
    val dayDifference = if (sameYear) {
        now.get(Calendar.DAY_OF_YEAR) - then.get(Calendar.DAY_OF_YEAR)
    } else {
        Int.MAX_VALUE
    }

    return when {
        dayDifference == 0 -> formatClockTime(epochMillis)
        dayDifference in 1..6 -> weekdayFormat.format(Date(epochMillis))
        else -> DateFormat.getDateInstance(DateFormat.SHORT).format(Date(epochMillis))
    }
}

fun formatDateTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    return DateFormat
        .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))
}

private val weekdayFormat: java.text.SimpleDateFormat
    get() = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
