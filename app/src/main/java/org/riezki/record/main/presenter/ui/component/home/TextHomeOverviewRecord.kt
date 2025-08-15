package org.riezki.record.main.presenter.ui.component.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.riezki.record.main.utils.MyTextUtils
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@Composable
fun TextHomeOverviewRecord(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = "Buat Konten Video",
            modifier = Modifier
                .padding(bottom = 12.dp)
                .align(Alignment.End),
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            textAlign = TextAlign.Right
        )
        Text(
            text = MyTextUtils.DESC_HOME_SCREEN_RECORD,
            modifier = Modifier
                .widthIn(max = 330.dp),
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            textAlign = TextAlign.Right,
        )
        Spacer(
            modifier = Modifier.height(18.dp)
        )
        HorizontalDivider(
            modifier = Modifier
                .width(200.dp)
                .align(Alignment.End),
            thickness = 1.dp
        )
    }
}

@Preview
@Composable
private fun TextHomeOverviewPrev() {
    RecordTheme {
        TextHomeOverviewRecord()
    }
}