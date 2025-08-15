package org.riezki.record.main.presenter.event

import android.content.Context
import org.riezki.record.main.presenter.state.PostLoginAndRegisterData
import org.riezki.record.main.presenter.state.RecordAndCameraState
import org.riezki.record.core.domain.model.FileInfoDomain

/**
 * @author riezky maisyar
 */

sealed interface ActionEvent {
    data class ActionRecordingState(val recordAndCameraState: RecordAndCameraState) : ActionEvent
    data class ActionCameraState(val isCameraOn: Boolean) : ActionEvent
    data class ActionStartServer(val fileInfoDomain: FileInfoDomain, val context: Context) : ActionEvent
    data class ActionSetVideoSettingWithHighQuality(val isHighQuality: Boolean) : ActionEvent
    data class ActionSetAudioSource(val audioSource: String) : ActionEvent
    data class ActionSetUrlDashboard(val url: String) : ActionEvent
    data class ActionSetScreenSaverOn(val isScreenSaverOn: Boolean) : ActionEvent
    data class ActionSaveSettingCms(
        val urlHost: String,
        val webSocketUrl: String
    ) : ActionEvent
    data class ActionSetDelayContentCms(val delay: String) : ActionEvent
    data class ActionDownloadUpdateApk(val url: String) : ActionEvent
    data class ActionForLoginAndRegisterCms(val context: Context, val data: PostLoginAndRegisterData) : ActionEvent
    data class ActionSetRtmpUrl(val url: String) : ActionEvent
    data class ActionSetUrlUpdateApk(val url: String) : ActionEvent
    data class ActionDeviceName(val deviceName: String) : ActionEvent
    data class ActionShowFileManagerScreen(val isShowed: Boolean) : ActionEvent

    data object ActionRefreshDataVideoFiles : ActionEvent
    data object ActionStopServer : ActionEvent
}