package org.riezki.record.camera

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.riezki.record.camera.ui.theme.SenPressTheme
import org.riezki.record.main.presenter.ui.component.camera.CameraFloatingPip

class FullCameraActivity : ComponentActivity() {

    private var layoutViewBounds = Rect()

    private val isPipSupported by lazy {
        packageManager.hasSystemFeature(
            PackageManager.FEATURE_PICTURE_IN_PICTURE
        )
    }

    private var isEnterPipActivity by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()

        val intent = intent
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val isEnterToPip = intent.extras?.getBoolean("isEnterToPip") == true

        if (isEnterToPip) {
            if (isPipSupported) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    updatePipParams()?.let {
                        enterPictureInPictureMode(it)
                    }
                }
            }
        }

        println("isEnterPip: $isEnterPipActivity")

        setContent {
            SenPressTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {

                    CameraFloatingPip(
                        modifier = Modifier
                            .clickable {
                                if (isPipSupported) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        updatePipParams()?.let {
                                            enterPictureInPictureMode(it)
                                            /*val intentAction = Intent(Intent.ACTION_MAIN)
                                            intentAction.addCategory(Intent.CATEGORY_HOME)*/
//                                            intentAction.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
//                                            startActivity(intentAction)
                                        }
                                    }
                                }
                            },
                        rectLayout = {
                            layoutViewBounds = it
                        }
                    )
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (isPipSupported) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                updatePipParams()?.let {
                    enterPictureInPictureMode(it)
                }
            }
        }
    }

    private fun updatePipParams(): PictureInPictureParams? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PictureInPictureParams.Builder()
                .setSourceRectHint(layoutViewBounds)
                .setAspectRatio(Rational(16, 9))
                .setAutoEnterEnabled(true)
                .setActions(
                    listOf()
                )
                .build().apply {
                    setPictureInPictureParams(this)
                }
        } else null
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
    }

    //saat fokus berada atau tidaknya pada saat menggunakan aplikasi
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
    }
}