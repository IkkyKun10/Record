package org.riezki.record.main.presenter.ui.component.record

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@Composable
fun RtmpSetUrlComponent(
    rtmpUrlFromDataStore: String,
    onRtmpUrlChange: (ActionEvent) -> Unit,
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
) {

    var urlRtmp by remember { mutableStateOf(rtmpUrlFromDataStore) }

    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Card(
            modifier = modifier
                .padding(horizontal = 30.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "RTMP",
                    modifier = Modifier
                        .fillMaxWidth(),
                    maxLines = 1,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp
                )

                Spacer(
                    modifier = Modifier.height(40.dp)
                )

                Text(
                    text = "Silahkan masukkan alamat RTMP anda yang sesuai.",
                    modifier = Modifier,
                    color = Color.Black
                )

                Spacer(
                    modifier = Modifier.height(40.dp)
                )

                Text(
                    text = "URL",
                    modifier = Modifier,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = urlRtmp,
                    onValueChange = {
                        urlRtmp = it
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "rtmp://streaming.sentuhdigital.id/",
                            color = Color.Black.copy(0.7f)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors().copy(
                        focusedContainerColor = Color.Gray.copy(0.3f),
                        unfocusedContainerColor = Color.Gray.copy(0.3f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )


                Spacer(
                    modifier = Modifier.height(30.dp)
                )

                Button(
                    onClick = {
                        onRtmpUrlChange(
                            ActionEvent.ActionSetRtmpUrl(urlRtmp)
                        )
                        onDismissRequest()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Konfirmasi",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun RtmpSetUrlComponentPrev() {
    RecordTheme {
        RtmpSetUrlComponent(
            rtmpUrlFromDataStore = "",
            onRtmpUrlChange = {},
            onDismissRequest = {}
        )
    }
}