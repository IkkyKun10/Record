package org.riezki.record.main.presenter.ui.component.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.riezki.record.R
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.HomeOptionBtn(
    modifier: Modifier = Modifier,
    onRecordPageClick: (Int) -> Unit,
    onDashboardPageClick: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {

    val recordResId = R.drawable.record_ic_new

        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(55.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            TextHomeOverviewRecord(
                modifier = modifier
            )
            Spacer(
                modifier = Modifier
                    .width(40.dp)
            )
            Image(
                painter = painterResource(recordResId),
                contentDescription = "Record",
                modifier = Modifier
                    .size(150.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() } // This is mandatory
                    ) { onRecordPageClick(recordResId) }
                    .sharedElement(
                        state = rememberSharedContentState("home/record"),
                        animatedVisibilityScope = animatedVisibilityScope!!,
                        boundsTransform = { _, _ ->
                            tween(durationMillis = 1000)
                        }
                    )

            )
            Spacer(
                modifier = Modifier
                    .width(30.dp)
            )
            Image(
                painter = painterResource(R.drawable.dashboard_ic_new),
                contentDescription = "Dashboard",
                modifier = Modifier
                    .size(150.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() } // This is mandatory
                    ) { onDashboardPageClick() }
            )
            Spacer(
                modifier = Modifier
                    .width(40.dp)
            )
            TextHomeOverviewDashboard(
                modifier = modifier
                    .offset(y = (-10).dp)
            )
        }
}


@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun SharedTransitionScope.HomeOptionBtnPrev() {
    RecordTheme {
        HomeOptionBtn(
            onRecordPageClick = { },
            onDashboardPageClick = { },
        )
    }
}