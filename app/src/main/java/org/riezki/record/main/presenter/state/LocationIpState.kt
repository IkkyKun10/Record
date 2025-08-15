package org.riezki.record.main.presenter.state

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * @author riezky maisyar
 */

@Parcelize
data class LocationIpState(
    val country: String? = "",
    val city: String? = "",
    val regionName: String? = "",
    val isp: String? = "",
    val query: String? = "",
    val region: String? = "",
    val longitude: Double? = null,
    val latitude: Double? = null,
) : Parcelable