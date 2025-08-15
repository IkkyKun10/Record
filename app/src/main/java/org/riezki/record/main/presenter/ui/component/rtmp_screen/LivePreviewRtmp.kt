package com.sentuh.spres_robin.presenter.ui.component.rtmp_screen

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.rtmp.RtmpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.PlayerView

/**
 * @author riezky maisyar
 */

@OptIn(UnstableApi::class)
@Composable
fun LivePreviewRtmp(
    modifier: Modifier = Modifier,
    rtmpUrl: String,
    context: Context,
) {
    val exoPlayer = remember {
        mutableStateOf<ExoPlayer?>(null)
    }

    DisposableEffect(key1 = rtmpUrl) {
        exoPlayer.value = ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(Uri.parse(rtmpUrl))
            val mediaSource = ProgressiveMediaSource.Factory(RtmpDataSource.Factory())
                .createMediaSource(mediaItem)
            setMediaSource(mediaSource)
            prepare()
            playWhenReady = true
        }

        onDispose {
            exoPlayer.value?.release()
            exoPlayer.value = null
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxSize(),
        factory = {
            PlayerView(context).apply {
                player = exoPlayer.value
            }
        },
        update = {
            it.player = exoPlayer.value
        }
    )
}