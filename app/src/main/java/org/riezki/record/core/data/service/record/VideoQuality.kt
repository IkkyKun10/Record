package org.riezki.record.core.data.service.record

/**
 * @author riezky maisyar
 */

enum class VideoBitrateQuality(val value: Int) {
    MEDIUM(5000_000),
    HIGH(12_000_000)
}

enum class VideoFramRateQuality(val value: Int) {
    MEDIUM(30),
    HIGH(60)
}


sealed class Quality(val medium: Int, val high: Int) {
    data object VideoBitrateQuality : Quality(5000_000, 12_000_000)
    data object VideoFramRateQuality : Quality(30, 60)
}