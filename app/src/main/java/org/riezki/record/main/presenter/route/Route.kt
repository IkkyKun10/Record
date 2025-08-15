package org.riezki.record.main.presenter.route

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

sealed interface Route {
    @Serializable
    data object Home : Route

    @Serializable
    data object RecordPage : Route

    @Serializable
    data object DashboardPage : Route

    @Serializable
    data class RtmpPage(
        val urlRtmp: String
    ): Route
}

enum class Page {
    Home, Camera, Record, Dashboard
}