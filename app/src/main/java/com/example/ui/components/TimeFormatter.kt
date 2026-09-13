package com.example.ui.components

data class TimeRemaining(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val hasArrived: Boolean
)

fun calculateTimeRemaining(targetTimeMillis: Long): TimeRemaining {
    val currentTime = System.currentTimeMillis()
    val diff = targetTimeMillis - currentTime
    if (diff <= 0) {
        return TimeRemaining(0, 0, 0, 0, true)
    }

    val totalSeconds = diff / 1000
    val days = totalSeconds / (24 * 3600)
    val hours = (totalSeconds % (24 * 3600)) / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return TimeRemaining(days, hours, minutes, seconds, false)
}

fun TimeRemaining.toCompactString(): String {
    if (hasArrived) return "Event has arrived"
    val parts = mutableListOf<String>()
    if (days > 0) parts.add("${days}d")
    if (hours > 0 || days > 0) parts.add("${hours}h")
    if (minutes > 0 || hours > 0 || days > 0) parts.add("${minutes}m")
    parts.add("${seconds}s")
    return parts.joinToString(" ")
}
