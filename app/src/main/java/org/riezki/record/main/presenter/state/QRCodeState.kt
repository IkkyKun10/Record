package org.riezki.record.main.presenter.state

import android.graphics.Bitmap
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class QRCodeState(
    var isLoading: Boolean = false,
    val bitmapQrCode: Bitmap? = null,
) : Parcelable
