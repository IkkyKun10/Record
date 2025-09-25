package org.riezki.record.main.presenter.ui.component.camera

import android.graphics.Rect
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAndroidRectF
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toRect
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.riezki.record.main.utils.getCameraProvider
import org.riezki.record.ui.theme.RecordTheme

/**
 * @author riezky maisyar
 */

@Composable
fun CameraFloatingPip(
    modifier: Modifier = Modifier,
    rectLayout: (Rect) -> Unit,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var cameraProvider by remember { mutableStateOf(ProcessCameraProvider.getInstance(context).get()) }

    LaunchedEffect(Unit) {
        cameraProvider = context.getCameraProvider()
    }

//    Card(
//        modifier = modifier
////            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
////            .pointerInput(Unit) {
////                detectDragGestures { change, dragAmount ->
////                    change.consume()
////                    offsetX += dragAmount.x
////                    offsetY += dragAmount.y
////                }
////            }
//            .fillMaxSize(),
//        shape = RectangleShape
//    ) {}
    Box(
        modifier = modifier
            .aspectRatio(16f / 9)
            .fillMaxSize()
    ) {
        val lensFacing = remember {
            if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                CameraSelector.LENS_FACING_FRONT
            } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                CameraSelector.LENS_FACING_BACK
            } else {
                // No camera available
                CameraSelector.LENS_FACING_BACK // Default or handle error
            }
        }
        val lifecycleOwner = LocalLifecycleOwner.current
        val previewView = remember {
            PreviewView(context)
        }

        val resolutionSelector = ResolutionSelector
            .Builder()
            .setResolutionStrategy(
                ResolutionStrategy(
                    Size(1280, 720),
                    ResolutionStrategy.FALLBACK_RULE_NONE
                )
            )
            .build()

        val preview = remember {
            Preview.Builder()
                .setResolutionSelector(resolutionSelector)
                .build()
        }

        val cameraxSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()

        // Effect to manage camera lifecycle
        DisposableEffect(lensFacing) {
            scope.launch {
                cameraProvider = context.getCameraProvider()
                val surfaceProvider = previewView.surfaceProvider

                withContext(Dispatchers.Main) {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraxSelector,
                        preview
                    )
                    preview.surfaceProvider = surfaceProvider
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
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned {
                    rectLayout(
                        it
                            .boundsInWindow()
                            .toAndroidRectF()
                            .toRect()
                    )
                }
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun CameraFloatingPrev() {
    RecordTheme {
        CameraFloatingPip(rectLayout = {})
    }
}