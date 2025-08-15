package org.riezki.record.main.presenter.ui.component.record

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.riezki.record.core.domain.model.FileInfoDomain
import org.riezki.record.main.utils.FileUtils.createVideoThumb
import org.riezki.record.ui.theme.GreyStroke
import androidx.core.graphics.createBitmap

/**
 * @author riezky maisyar
 */

@Composable
fun ItemFileComponent(
    modifier: Modifier = Modifier,
    fileInfoDomain: FileInfoDomain,
    onItemClick: (FileInfoDomain) -> Unit
) {
    val context = LocalContext.current
    val uriVideo = remember(fileInfoDomain) { fileInfoDomain.path?.toUri() }

    var bitmap by remember { mutableStateOf<Bitmap?>(createBitmap(1, 1)) }

    LaunchedEffect(Unit) {
        launch {
            withContext(Dispatchers.Main) {
                uriVideo?.let { uri ->
                    snapshotFlow { uri }.collect {
                        bitmap = createVideoThumb(context, it)
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .clickable {
                onItemClick(fileInfoDomain)
            }
            .fillMaxWidth()
    ) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(55.dp)
                    .height(40.dp)
                    .padding(top = 3.dp, bottom = 3.dp, end = 6.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(bitmap)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Preview",
                    modifier = Modifier
                        .fillMaxSize()
                )
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier
                        .width(10.dp)
                        .height(10.dp)
                )
            }

            Text(
                text = if (fileInfoDomain.name.toString().length < 10) {
                    fileInfoDomain.name.toString()
                } else fileInfoDomain.name.toString().substring(0, 15) + "..." + fileInfoDomain.name.toString()
                    .substring(
                        fileInfoDomain.name.toString().length - 15, fileInfoDomain.name.toString().length
                    ),
                fontSize = 10.sp,
                textAlign = TextAlign.Start,
                modifier = modifier
                    .weight(1f)
                    .padding(end = 18.dp, start = 5.dp),
                maxLines = 1,
            )
            Text(
                text = fileInfoDomain.type.toString(),
                fontSize = 10.sp,
                textAlign = TextAlign.End,
                modifier = modifier
                    .wrapContentWidth(Alignment.End)
                    .padding(end = 8.dp),
                maxLines = 1,
            )
            Text(
                text = fileInfoDomain.size.toString(),
                fontSize = 10.sp,
                textAlign = TextAlign.End,
                modifier = modifier
                    .wrapContentWidth(Alignment.End),
                maxLines = 1,
            )
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape),
            thickness = 2.dp,
            color = GreyStroke
        )
    }
}