package org.riezki.record.main.presenter.ui.component.settings

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.riezki.record.main.presenter.ui.component.CloseCardComponent
import org.riezki.record.core.data.utils.Constant
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.ui.theme.BgCardRadioButtonAudioSource
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@Composable
fun DialogSettingCard(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
    onCheckedSwitchVideoQualityChange: (ActionEvent) -> Unit,
    onCheckedAudioSourceChange: (ActionEvent) -> Unit,
    videoWithHighQuality: Boolean = false,
    audioSource: String = "Default"
) {
    var checked by remember { mutableStateOf(videoWithHighQuality) }
    val radioOptions = listOf(Constant.AUDIO_DEFAULT, Constant.AUDIO_MIC)
    val (selectedOption, onOptionSelected) = remember { mutableStateOf(audioSource) }

    Dialog(
        onDismissRequest = {},
    ) {
        Box(
            modifier = modifier,
        ) {
            Card(
                modifier = Modifier
                    .padding(
                        top = 30.dp,
                        end = 30.dp
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Setting",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Video Quality",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .weight(0.9f)
                        )

                        Column(
                            modifier = Modifier
                                .weight(0.1f)
                        ) {
                            Switch(
                                checked = checked,
                                onCheckedChange = {
                                    onCheckedSwitchVideoQualityChange(
                                        ActionEvent.ActionSetVideoSettingWithHighQuality(it)
                                    )
                                    checked = it
                                },
                                thumbContent = if (checked) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(SwitchDefaults.IconSize),
                                        )
                                    }
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Low",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "High",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Text(
                        text = "Audio Source",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(top = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 18.dp,
                                bottom = 18.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        radioOptions.forEach { text ->
                            Card(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp)
                                    .weight(0.5f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = BgCardRadioButtonAudioSource
                                )
                            ) {
                                Row(
                                    modifier = Modifier,
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    RadioButton(
                                        selected = (text == selectedOption),
                                        onClick = {
                                            onOptionSelected(text)
                                            onCheckedAudioSourceChange(
                                                ActionEvent.ActionSetAudioSource(text)
                                            )
                                        },
                                        interactionSource = remember { MutableInteractionSource() }
                                    )
                                    Text(
                                        text = text,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CloseCardComponent(
                modifier = Modifier
                    .align(Alignment.TopEnd),
                onDismissRequest = onDismissRequest
            )
        }
    }
}

@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Composable
private fun DialogSettingCardPrev() {
    RecordTheme {
        DialogSettingCard(
            onDismissRequest = {},
            onCheckedSwitchVideoQualityChange = {},
            onCheckedAudioSourceChange = {}
        )
    }
}