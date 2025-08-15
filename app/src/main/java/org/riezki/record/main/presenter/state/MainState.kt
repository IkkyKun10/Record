package org.riezki.record.main.presenter.state

import android.graphics.Bitmap
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * @author riezky maisyar
 */

@Parcelize
data class MainState(
    val recordAndCameraState: RecordAndCameraState = RecordAndCameraState(),
    val locationIpState: LocationIpState = LocationIpState(),
    val isLoading: Boolean = false,
    val bitmapQrCode: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888),
) : Parcelable