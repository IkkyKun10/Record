package org.riezki.record.main.presenter.ui.component.home

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.constraintlayout.compose.ConstraintLayout

/**
 * @author riezky maisyar
 */

@Composable
fun LoadingDialog(
    modifier: Modifier = Modifier
) {
    Dialog (
        onDismissRequest = {}
    ) {
        ConstraintLayout {
            val (progress, loading) = createRefs()

            CircularProgressIndicator(
                modifier = Modifier.constrainAs(loading) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )

            LinearProgressIndicator(
                modifier = Modifier.constrainAs(progress) {
                    top.linkTo(loading.bottom, margin = 16.dp)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            )
        }
    }
}