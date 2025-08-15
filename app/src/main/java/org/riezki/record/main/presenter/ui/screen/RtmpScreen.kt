package org.riezki.record.main.presenter.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.sentuh.spres_robin.presenter.ui.component.rtmp_screen.LivePreviewRtmp

/**
 * @author riezky maisyar
 */

@Composable
fun RtmpScreen(
    modifier: Modifier = Modifier,
    rtmpUrl: String,

) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize(),
    ) {
        LivePreviewRtmp(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16/9f),
            rtmpUrl = rtmpUrl,
            context = context
        )
    }
}