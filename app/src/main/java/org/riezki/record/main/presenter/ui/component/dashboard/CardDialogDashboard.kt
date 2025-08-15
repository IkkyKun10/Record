package org.riezki.record.main.presenter.ui.component.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@Composable
fun CardDialogDashboard(
    modifier: Modifier = Modifier,
    onConfirmClick: (linkUrl: String) -> Unit
) {
    var textUrl by remember { mutableStateOf("") }
    var showDialogInputUrl by remember { mutableStateOf(false) }

    val confirmLinkUrl = rememberUpdatedState(
        "https://$textUrl"
    )

    Column(
        modifier = modifier.imePadding()
    ) {
        Text(
            text = if (showDialogInputUrl) "Ketuk untuk menyembunyikan" else "Ketuk untuk menampilkan",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 4.dp)
                .clickable {
                    showDialogInputUrl = !showDialogInputUrl
                },
            fontSize = 12.sp
        )

        Icon(
            imageVector = if (showDialogInputUrl) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
            contentDescription = "Close",
            tint = Color.Black,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable {
                    showDialogInputUrl = !showDialogInputUrl
                }
        )

        AnimatedVisibility(
            visible = showDialogInputUrl,
        ) {
            Card(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .wrapContentWidth()
                    .wrapContentHeight(),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Dashboard Panel",
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 14.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        fontSize = 16.sp
                    )

                    Spacer(
                        modifier = Modifier
                            .height(10.dp)
                    )

                    Text(
                        text = "Masukkan Kode URL",
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier
                            .height(10.dp)
                    )

                    OutlinedTextField(
                        value = textUrl,
                        onValueChange = {
                            textUrl = it
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        shape = RoundedCornerShape(10.dp),
                        prefix = {
                            Text(text = "https://")
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    // Mendapatkan ukuran layar penuh
//            val displayMetrics = DisplayMetrics()
//            val windowManager = applicationContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
//            windowManager.defaultDisplay.getMetrics(displayMetrics)
//
//            val width = displayMetrics.widthPixels
//            val height = displayMetrics.heightPixels
//
//
//            // Menentukan save path untuk rekaman (misal di penyimpanan eksternal)
//            val savePath: String = Environment.getExternalStorageDirectory().absolutePath + "/screenRecording.mp4"
//
//            // Menentukan frame rate (misal 30 fps)
//            val frameRate = 30
//            val recordResult = systemHelper?.startScreenRecorder(
//                width,
//                height,
//                frameRate,
//                savePath
//            )
//            recordResult?.let {
//                isRecording = true
//            }
//            println("record result: $recordResult")

                    Button(
                        onClick = {
                            onConfirmClick(confirmLinkUrl.value)
                        },
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "Simpan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

}

@Preview
@Composable
private fun CardDialogDashboardPrev() {
    RecordTheme {
        CardDialogDashboard(
            onConfirmClick = {}
        )
    }
}