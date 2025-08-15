package org.riezki.record.core.data.receiver.pip

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.riezki.record.camera.FullCameraActivity
import org.riezki.record.main.presenter.MainActivity
import kotlin.jvm.java

/**
 * @author riezky maisyar
 */

class FullCameraPipReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val isEnterToPip = intent?.extras?.getBoolean("isEnterToPip")
        Intent(context, FullCameraActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("isEnterToPip", isEnterToPip)
            context.startActivity(this)
        }
        println("Clicked from Pip action")
    }
}

class HomePipReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context?.startActivity(this)
        }
    }
}