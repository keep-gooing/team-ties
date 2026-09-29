package com.oleshchuk.teamties.feature.chats.presentation.conversation

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.oleshchuk.teamties.feature.chats.presentation.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Immutable
class MessageTimeFormatter(
    private val context: Context,
    is24Hour: Boolean,
    private val locale: Locale,
) {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val clockFormatter = DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a", locale)
    private val dayFormatter = DateTimeFormatter.ofPattern("d MMMM", locale)
    private val fullDayFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", locale)

    fun clock(epochMillis: Long): String {
        if (epochMillis <= 0L) return ""
        return clockFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zone))
    }

    fun day(epochMillis: Long): LocalDate {
        return Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    }

    fun dayLabel(date: LocalDate): String {
        val today = LocalDate.now(zone)
        return when {
            date == today -> context.getString(R.string.chats_day_today)
            date == today.minusDays(1) -> context.getString(R.string.chats_day_yesterday)
            date.year == today.year -> dayFormatter.format(date)
            else -> fullDayFormatter.format(date)
        }
    }

}

@Composable
fun rememberMessageTimeFormatter(): MessageTimeFormatter {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val is24Hour = DateFormat.is24HourFormat(context)
    val locale = configuration.locales[0] ?: Locale.getDefault()
    return remember(context, is24Hour, locale) {
        MessageTimeFormatter(context, is24Hour, locale)
    }
}
