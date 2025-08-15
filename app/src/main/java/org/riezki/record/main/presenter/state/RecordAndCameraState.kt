package org.riezki.record.main.presenter.state

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RecordAndCameraState(
    val isRecording: Boolean = false,
    val isStreaming: Boolean = false,
    val isAudioEnabled: Boolean = false,
    val isCameraOn: Boolean = false,
    val urlDashboard: String = "",
    val isShowManagerFile: Boolean = false
) : Parcelable
