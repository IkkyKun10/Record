package org.riezki.record.main.presenter.ui.component.record

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.riezki.record.R
import org.riezki.record.core.data.service.ServiceHelper
import org.riezki.record.core.data.utils.Constant
import org.riezki.record.ui.theme.RecordTheme
import org.riezki.record.ui.theme.RedNintendo

/**
 * @author riezky maisyar
 */

@Composable
fun LiveOptionChooseComponent(
    modifier: Modifier = Modifier,
    onLiveOptionClick: () -> Unit,
    onPengamatClick: () -> Unit,
    onDissmissRequest: () -> Unit,
    isStreaming: Boolean,
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDissmissRequest,
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 80.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .padding(horizontal = 32.dp)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .clickable {
                                onLiveOptionClick()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.penyiar),
                            contentDescription = null,
                            modifier = Modifier
                                .size(120.dp)
                        )

                        Text(
                            text = stringResource(R.string.penyiar),
                            modifier = Modifier
                                .offset(y = (-20).dp),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(
                        modifier = Modifier
                            .width(50.dp)
                    )

                    Column(
                        modifier = Modifier
                            .clickable {
                                onPengamatClick()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.pengamat),
                            contentDescription = null,
                            modifier = Modifier
                                .size(120.dp),
                        )

                        Text(
                            text = stringResource(R.string.pengamat),
                            modifier = Modifier
                                .offset(y = (-20).dp),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (isStreaming) {
                    Button(
                        onClick = {
                            ServiceHelper.triggerStopRtmpService(
                                context = context,
                                action = Constant.ACTION_STOP_STREAMING
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors().copy(
                            containerColor = RedNintendo
                        )
                    ) {
                        Text(
                            text = "Stop Live Broadcast",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LiveOptionChooseComponentPrev() {
    RecordTheme {
        LiveOptionChooseComponent(
            onLiveOptionClick = {},
            onPengamatClick = {},
            onDissmissRequest = {},
            isStreaming = false
        )
    }
}