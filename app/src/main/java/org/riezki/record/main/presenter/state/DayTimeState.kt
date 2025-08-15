package org.riezki.record.main.presenter.state

/**
 * @author riezky maisyar
 */

data class DayTimeState(
    val day: String,
    val monthName: String,
    val year: Int,
    val dateOfDay: Int,
    val hour: Int,
    val minute: Int,
    val month: Int
)