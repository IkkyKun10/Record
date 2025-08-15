package org.riezki.record.main.presenter.ui.component.record

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import org.riezki.record.ui.theme.RecordTheme
import org.riezki.record.ui.theme.StrokeButton

/**
 * @author riezky maisyar
 */

@Composable
fun DetailFileManagerScreen(
    modifier: Modifier = Modifier,
    onClickShowQr: () -> Unit,
    onCLickVideo: () -> Unit,
    nameOfVideo: String,
    onDismissRequest: () -> Unit,
    bitmap: Bitmap
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .padding(
                    top = 30.dp,
                    end = 30.dp
                ),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Text(
                    text = nameOfVideo,
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .align(Alignment.CenterHorizontally),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .height(200.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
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
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Play Circle",
                            tint = Color.White,
                            modifier = Modifier
                                .size(100.dp)
                                .padding(16.dp)
                                .clickable {
                                    onCLickVideo()
                                },
                        )
                    }
                }
                Button(
                    onClick = { onClickShowQr() },
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .align(Alignment.CenterHorizontally),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White
                    ),
                    border = BorderStroke(2.dp, StrokeButton),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = "Show QR",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopEnd)
                .wrapContentSize(),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 12.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(6.dp),
            onClick = onDismissRequest
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.Black,
                modifier = Modifier
                    .padding(6.dp)
                    .size(18.dp)
            )
        }
    }
}

@Preview
@Composable
private fun CardVideoScreenPrev() {
    RecordTheme {
        DetailFileManagerScreen(
            nameOfVideo = "SN09172457",
            onClickShowQr = {},
            onCLickVideo = {},
            onDismissRequest = {},
            bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        )
    }
}