package org.riezki.record.core.domain.listener

import android.location.Location
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface ILocationManager {
    fun trackLocation() : Flow<Location>
    fun getLastedLocation(onResult: (Location) -> Unit)
    fun getLastKnownLocation(): Location?

    class LocationException(message: String) : Exception(message)
}