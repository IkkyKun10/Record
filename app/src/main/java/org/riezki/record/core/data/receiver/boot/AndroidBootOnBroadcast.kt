package org.riezki.record.core.data.receiver.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import org.riezki.record.core.data.local.data_store.SenpressDataStoreImpl
import org.riezki.record.core.domain.local_persistent.SenpressDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * @author riezky maisyar
 */

class AndroidBootOnBroadcast : BroadcastReceiver() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            context?.let {
                if (Settings.canDrawOverlays(it)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Log.i(TAG, "onReceive: ACTION_BOOT_COMPLETED triggered")
//                        val overlayIntent = Intent(context, ScreenSaverService::class.java)
//                        ContextCompat.startForegroundService(it, overlayIntent)
                    }
                }

                val dataStore: SenpressDataStore = SenpressDataStoreImpl(it)

                scope.launch {
                    dataStore.initialize()
                    Log.i(TAG, "Datastore initialize on ACTION_BOOT_COMPLETED")
                }
            }
        }
    }

    companion object {
        private val TAG = AndroidBootOnBroadcast::class.java.simpleName
    }
}