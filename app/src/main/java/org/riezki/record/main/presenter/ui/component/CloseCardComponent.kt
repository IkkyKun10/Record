package org.riezki.record.main.presenter.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * @author riezky maisyar
 */

@Composable
fun CloseCardComponent(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit
) {
    Card(
        modifier = modifier
            .padding(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        onClick = onDismissRequest
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = Color.Black,
            modifier = Modifier
                .padding(12.dp)
        )
    }
}

@Composable
fun MinimumCardComponent(
    modifier: Modifier = Modifier,
    onClickListener: () -> Unit
) {
    Card(
        modifier = modifier
            .padding(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 12.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        onClick = onClickListener
    ) {
        Icon(
            imageVector = Icons.Default.Minimize,
            contentDescription = "Minimize",
            tint = Color.Black,
            modifier = Modifier
                .padding(12.dp)
        )
    }
}