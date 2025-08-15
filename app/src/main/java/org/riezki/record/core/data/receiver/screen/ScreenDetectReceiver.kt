package org.riezki.record.core.data.receiver.screen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * @author riezky maisyar
 */

class ScreenDetectReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                Log.d("ScreenDetectReceiver", "Screen is ON")
            }
            Intent.ACTION_SCREEN_OFF -> {
                Log.d("ScreenDetectReceiver", "Screen is OFF")
            }
            Intent.ACTION_SHUTDOWN -> {
                Log.d("ScreenDetectReceiver", "Device is shutting down")
            }
        }
    }

    private fun sendScreenStatusToServer(isScreenOn: Boolean) {}
}