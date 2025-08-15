package org.riezki.record.main.presenter.ui.component.record

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.riezki.record.R
import org.riezki.record.ui.theme.Grey80
import org.riezki.record.ui.theme.RecordTheme
import org.riezki.record.ui.theme.White

/**
 * @author riezky maisyar
 */

@Composable
fun TimerFloatingComponent(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.record_timer_ic,
    hours: String = "00",
    minutes: String = "00",
    seconds: String = "00",
    onStopClick: () -> Unit = {}
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = modifier
//            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
//            .pointerInput(Unit) {
//                detectDragGestures { change, dragAmount ->
//                    change.consume()
//                    offsetX += dragAmount.x
//                    offsetY += dragAmount.y
//                }
//            }
            .padding(top = 16.dp)
            .background(
                color = Grey80,
                shape = shape
            )
//            .wrapContentSize()
            .clip(shape)
            .clickable {
                onStopClick()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = "timer icon",
            modifier = Modifier
                .size(40.dp)
        )
        Text(
            text = "$hours:$minutes:$seconds",
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .padding(end = 10.dp)
                .offset(x = (-1).dp),
            color = White

        )
    }
}

@Preview
@Composable
private fun TimerFloatingComponentPrev() {
    RecordTheme {
        TimerFloatingComponent()
    }
}