package org.riezki.record.core.data.receiver.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * @author riezky maisyar
 */

class AndroidBootOffBroadcast : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SHUTDOWN -> {
                Log.e(
                    AndroidBootOffBroadcast::class.java.simpleName,
                    "App is Shutting Down"
                )
            }
        }
    }
}