package org.riezki.record.main.presenter.ui.component.camera

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.main.utils.getCameraProvider
import kotlin.math.roundToInt

/**
 * @author riezky maisyar
 */

@Composable
fun CameraFloating(
    modifier: Modifier = Modifier,
    onCloser: (ActionEvent) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current

    var cameraProvider by remember { mutableStateOf(ProcessCameraProvider.getInstance(context).get()) }

    LaunchedEffect(Unit) {
        cameraProvider = context.getCameraProvider()
    }

    Card(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .width(250.dp)
            .height(130.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val lensFacing = CameraSelector.LENS_FACING_BACK
            val lifecyleOwner = LocalLifecycleOwner.current
            val preview = Preview.Builder().build()
            val previewView = remember {
                PreviewView(context)
            }
            val cameraxSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()

            DisposableEffect(lensFacing) {
                scope.launch {
                    cameraProvider = context.getCameraProvider()
                    val surfaceProvider = previewView.surfaceProvider

                    withContext(Dispatchers.Main) {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecyleOwner, cameraxSelector, preview)
                        preview.setSurfaceProvider(surfaceProvider)
                    }
                }

                onDispose {
                    cameraProvider.unbindAll()
                }
            }

            AndroidView(
                factory = {
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 16.dp)
                    .clickable {
                        onCloser(ActionEvent.ActionCameraState(false))
                    },
                tint = Color.White
            )
        }
    }

//        ConstraintLayout(
//            modifier = Modifier
//                .align(Alignment.TopEnd)
//        ) {
//            val (minimize, close) = createRefs()
//
//            CloseCardComponent(
//                modifier = Modifier
//                    .size(60.dp)
//                    .constrainAs(close) {
//                        top.linkTo(parent.top)
//                        end.linkTo(parent.end)
//                    },
//                onDismissRequest = {}
//            )
//
//            MinimumCardComponent(
//                modifier = Modifier
//                    .size(60.dp)
//                    .constrainAs(minimize) {
//                        top.linkTo(close.top)
//                        end.linkTo(close.start, margin = (-20).dp)
//                    },
//                onClickListener = {}
//            )
//        }
}