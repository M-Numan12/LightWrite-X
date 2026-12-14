package com.lightwritex.app.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    private val dateTimeFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun formatTimestamp(timestampMs: Long): String {
        return dateTimeFormatter.format(Date(timestampMs))
    }

    fun formatTimeOnly(timestampMs: Long): String {
        return timeFormatter.format(Date(timestampMs))
    }

    fun formatDuration(durationMs: Long): String {
        return when {
            durationMs < 1000L -> "${durationMs} ms"
            durationMs < 60_000L -> String.format(Locale.US, "%.1f s", durationMs / 1000.0)
            else -> {
                val mins = durationMs / 60_000L
                val secs = (durationMs % 60_000L) / 1000L
                "${mins}m ${secs}s"
            }
        }
    }
}
