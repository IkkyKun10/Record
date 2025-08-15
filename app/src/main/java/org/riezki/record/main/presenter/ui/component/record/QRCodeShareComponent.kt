package org.riezki.record.main.presenter.ui.component.record

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.riezki.record.R
import org.riezki.record.core.data.mapper.getBitmapFromImage
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@Composable
fun QRCodeShareComponent(
    modifier: Modifier = Modifier,
    qrBitmap: Bitmap,
    onStopShareClick: () -> Unit = {}
) {
    Dialog(
        onDismissRequest = onStopShareClick
    ) {
        Card(
            modifier = modifier
                .height(IntrinsicSize.Max)
                .width(IntrinsicSize.Max)
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(30.dp)
                    .padding(bottom = 8.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR Code",
                    modifier = Modifier
                        .padding(14.dp)
                        .size(200.dp)
                )
                Button(
                    onClick = onStopShareClick,
                    modifier = Modifier
                ) {
                    Text(
                        text = "Stop Share",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun QRCodeShareComponentPrev() {
    RecordTheme {
        val bitmap = getBitmapFromImage(
            context = LocalContext.current,
            R.drawable.camera_ic_on
        )
        QRCodeShareComponent(
            qrBitmap = bitmap
        )
    }
}