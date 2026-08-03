package com.example.util

import java.util.Locale

object TimeFormatter {
    /**
     * Formats milliseconds into MM:SS.ss or HH:MM:SS.ss
     */
    fun formatMillis(totalMillis: Long): String {
        if (totalMillis <= 0) return "00:00.00"

        val millis = (totalMillis % 1000) / 10 // Hundredths of a second (00-99)
        val totalSeconds = totalMillis / 1000
        val seconds = totalSeconds % 60
        val totalMinutes = totalSeconds / 60
        val minutes = totalMinutes % 60
        val hours = totalMinutes / 60

        return if (hours > 0) {
            String.format(Locale.getDefault(), "%02d:%02d:%02d.%02d", hours, minutes, seconds, millis)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d.%02d", minutes, seconds, millis)
        }
    }

    /**
     * Formats milliseconds into short human readable string e.g., "1m 23.4s"
     */
    fun formatMillisShort(totalMillis: Long): String {
        if (totalMillis <= 0) return "0.0s"
        val seconds = (totalMillis / 1000.0)
        return if (seconds >= 60) {
            val mins = (totalMillis / 1000) / 60
            val secs = (totalMillis / 1000) % 60
            "${mins}m ${secs}s"
        } else {
            String.format(Locale.getDefault(), "%.2fs", seconds)
        }
    }

    /**
     * Formats date timestamp e.g., "Aug 3, 2026 • 14:30"
     */
    fun formatDate(timeMillis: Long): String {
        val sdf = java.text.SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault())
        return sdf.format(java.util.Date(timeMillis))
    }
}
