package org.riezki.record.core.data.service

import android.content.Context
import android.content.Intent
import android.os.Build
import org.riezki.record.core.data.service.record.RecordService
import org.riezki.record.core.data.service.rtmp.RtmpService
import org.riezki.record.core.data.service.rtmp.VideoSDKRtmp

object ServiceHelper {

    const val RTMP_URL = "rtmpUrl"
    const val DATA_INTENT = "data_intent"
    const val RESULT_CODE = "resultCode"


    fun triggerStartRecordService(
        context: Context,
        action: String,
        intent: Intent,
        resultCode: Int
    ) {
        Intent(context, RecordService::class.java).also {
            it.action = action
            it.putExtra("data", intent)
            it.putExtra("resultCode", resultCode)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(it)
            } else {
                context.startService(it)
            }
            println("Service started")
        }
    }

    fun triggerStopRecordService(
        context: Context,
        action: String
    ) {
        Intent(context, RecordService::class.java).also {
            it.action = action
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(it)
            } else {
                context.startService(it)
            }
            println("Service stopped")
        }
    }

    fun triggerStartRtmpService(
        context: Context,
        action: String,
        rtmpUrl: String,
        intent: Intent,
        resultCode: Int
    ) {
        Intent(context, RtmpService::class.java).also {
            it.action = action
            it.putExtra(RTMP_URL, rtmpUrl)
            it.putExtra(DATA_INTENT, intent)
            it.putExtra(RESULT_CODE, resultCode)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(it)
            } else {
                context.startService(it)
            }
        }
    }

    fun triggerStopRtmpService(
        context: Context,
        action: String
    ) {
        Intent(context, RtmpService::class.java).also {
            it.action = action

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(it)
            } else {
                context.startService(it)
            }
        }
    }

    fun triggerStartRtmpRTCService(
        context: Context,
        action: String,
        rtmpUrl: String,
        intent: Intent,
        resultCode: Int
    ) {
        Intent(context, VideoSDKRtmp::class.java).also {
            it.action = action
            it.putExtra(RTMP_URL, rtmpUrl)
            it.putExtra(DATA_INTENT, intent)
            it.putExtra(RESULT_CODE, resultCode)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(it)
            } else {
                context.startService(it)
            }
        }
    }

    fun triggerStopRtmpRTCService(
        context: Context,
        action: String
    ) {
        Intent(context, VideoSDKRtmp::class.java).also {
            it.action = action

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(it)
            } else {
                context.startService(it)
            }
        }
    }
}