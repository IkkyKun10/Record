package org.riezki.record.main.presenter.ui.component.record

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.riezki.record.R
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.main.utils.MyTextUtils
import org.riezki.record.ui.theme.BlueNintendo
import org.riezki.record.ui.theme.RecordTheme
import org.riezki.record.ui.theme.RedNintendo
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@Composable
fun SecondPanelRecord(
    modifier: Modifier = Modifier,
    isShareBtnClicked: Boolean = false,
    isSettingClicked: Boolean = false,
    isBroadCastClicked: Boolean = false,
    onRecordIconClick: () -> Unit,
    onShareIconClick: (Boolean) -> Unit,
    onSettingIconClick: (Boolean) -> Unit,
    onBroadcastIconClick: (Boolean) -> Unit,
    onCameraIconClick: (ActionEvent) -> Unit,
    isRecording: Boolean = false,
    isCameraOn: Boolean = false,
    enterToPictureInPicture: () -> Unit,
    context: Context
) {

    val scope = rememberCoroutineScope()
    val contextCmp = LocalContext.current

    Column(
        modifier = modifier
            .padding(end = 16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "Record",
            modifier = Modifier
                .padding(bottom = 8.dp),
            fontSize = 24.sp,
            color = Color.Black,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider(
            modifier = Modifier
                .padding(bottom = 15.dp, top = 10.dp)
                .width(300.dp),
            color = Color.Black,
            thickness = 1.dp,
        )
        Text(
            text = MyTextUtils.DESC_RECORD,
            modifier = Modifier
                .padding(bottom = 20.dp)
                .fillMaxWidth(0.4f),
            fontSize = 14.sp,
            color = Color.Black,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Right
        )

        Button(
            onClick = {
                onRecordIconClick()
                scope.launch {
                    delay(2.seconds)
                    enterToPictureInPicture()
                }
            },
            modifier = Modifier
                .padding(bottom = 25.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording) RedNintendo else BlueNintendo
            )
        ) {
            Text(
                text = if (isRecording) "Berhenti rekam" else "Mulai rekam",
                color = Color.White
            )
        }

        Row(
            modifier = modifier
                .wrapContentSize()
                .padding(
                    top = 20.dp,
                    start = 10.dp,
                    bottom = 20.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = if (isCameraOn) {
                        painterResource(R.drawable.camera_ic_on)
                    } else painterResource(R.drawable.camera_ic_new),
                    contentDescription = "Camera",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            onCameraIconClick(
                                ActionEvent.ActionCameraState(
                                    isCameraOn = !isCameraOn
                                )
                            )
                        }
                )
                Text(
                    text = "Camera",
                    modifier = Modifier,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.live_ic_new),
                    contentDescription = "Live",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            onBroadcastIconClick(!isBroadCastClicked)
                        }
                )
                Text(
                    text = "Live",
                    modifier = Modifier,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.share_ic_new),
                    contentDescription = "Share",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            onShareIconClick(!isShareBtnClicked)
                        }
                )
                Text(
                    text = "Share",
                    modifier = Modifier,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.setting_ic_new),
                    contentDescription = "Setting",
                    modifier = Modifier
                        .size(80.dp)
                        .clickable {
                            if (isRecording) {
                                Toast.makeText(
                                        contextCmp,
                                        "Untuk membuka setting anda harus menghentikan rekaman terlebih dahulu",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            } else {
                                onSettingIconClick(!isSettingClicked)
                            }
                        }
                )
                Text(
                    text = "Setting",
                    modifier = Modifier,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
private fun SecondPanelRecordPrev() {
    RecordTheme {
        SecondPanelRecord(
            onRecordIconClick = { },
            onShareIconClick = { },
            onSettingIconClick = { },
            onCameraIconClick = { },
            onBroadcastIconClick = { },
            enterToPictureInPicture = {},
            context = LocalContext.current
        )
    }
}