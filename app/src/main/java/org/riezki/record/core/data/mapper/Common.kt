package com.sentuh.spres_robin.data.mapper

/**
 * @author riezky maisyar
 */

fun formatTime(seconds: String, minutes: String, hours: String): String {
    return "$hours:$minutes:$seconds"
}

fun Int.pad(): String {
    return this.toString().padStart(2, '0')
}