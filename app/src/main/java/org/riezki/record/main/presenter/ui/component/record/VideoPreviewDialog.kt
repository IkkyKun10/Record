package org.riezki.record.main.presenter.ui.component.record

import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.FileDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.PlayerView
import java.io.File

/**
 * @author riezky maisyar
 */

@OptIn(UnstableApi::class)
@Composable
fun VideoPreviewDialog(
    modifier: Modifier = Modifier,
    videoFile: File,
    onDismissRequest: () -> Unit,
) {
    var isFullScreen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Dialog(
        onDismissRequest = { onDismissRequest() },
        properties = if (isFullScreen) {
            DialogProperties(
                usePlatformDefaultWidth = false
            )
        } else {
            DialogProperties()
        }
    ) {
        Card(
            modifier = modifier
                .then(
                    if (isFullScreen) {
                        modifier
                            .fillMaxSize()
                            .aspectRatio(16 / 9f)
                            .padding(vertical = 20.dp, horizontal = 60.dp)
                    } else {
                        modifier
                            .fillMaxSize(0.5f)
                    }
                )
                .animateContentSize(),
            shape = shape,
            colors = CardDefaults.cardColors().copy(
                containerColor = Color.Black
            )
        ) {
            val context = LocalContext.current

            val exoPlayer = remember {
                ExoPlayer.Builder(context)
                    .setSeekBackIncrementMs(5_000)
                    .setSeekForwardIncrementMs(5_000)
                    .build()
                    .apply {
                        val mediaItem = MediaItem.fromUri(Uri.fromFile(videoFile))
                        val mediaSource = ProgressiveMediaSource.Factory(FileDataSource.Factory())
                            .createMediaSource(mediaItem)
                        setMediaSource(mediaSource)
                        prepare()
                        playWhenReady = true
                    }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(key1 = lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                        Lifecycle.Event.ON_RESUME -> exoPlayer.play()
                        Lifecycle.Event.ON_DESTROY -> exoPlayer.release()
                        else -> Unit
                    }
                }

                lifecycleOwner.lifecycle.addObserver(observer)

                onDispose {
                    exoPlayer.release()
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            exoPlayer.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    super.onPlayerError(error)
                    error.message?.let {
                        Log.e("VideoPreviewDialog", it)
                    }
                    error.printStackTrace()
                }
            })

            AndroidView(
                factory = {
                    PlayerView(context).apply {
                        player = exoPlayer
                        setFullscreenButtonClickListener { fullScreenState ->
                            isFullScreen = fullScreenState
                            println("isFullScreen: $isFullScreen")
//                            if (isFullScreen) {
//                                context.findActivity()?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
//                                systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or
//                                                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
//                                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
//                                        )
//                            } else {
//                                context.findActivity()?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
//                                systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
//                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize(),
                update = {
                    it.player = exoPlayer
                }
            )
        }
    }
}