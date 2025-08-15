package org.riezki.record.main.presenter.ui.screen

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.riezki.record.R
import org.riezki.record.core.domain.model.FileInfoDomain
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.main.presenter.state.DayTimeState
import org.riezki.record.main.presenter.state.MainState
import org.riezki.record.main.presenter.ui.component.record.DetailFileManagerScreen
import org.riezki.record.main.presenter.ui.component.record.FileManagerScreen
import org.riezki.record.main.presenter.ui.component.record.LiveOptionChooseComponent
import org.riezki.record.main.presenter.ui.component.record.QRCodeShareComponent
import org.riezki.record.main.presenter.ui.component.record.RtmpSetUrlComponent
import org.riezki.record.main.presenter.ui.component.record.SecondPanelRecord
import org.riezki.record.main.presenter.ui.component.record.VideoPreviewDialog
import org.riezki.record.main.presenter.ui.component.settings.DialogSettingCard
import org.riezki.record.main.utils.FileUtils
import org.riezki.record.ui.theme.RecordTheme
import java.io.File
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RecordPageScreen(
    context: Context,
    modifier: Modifier = Modifier,
    @DrawableRes backgroundResId: Int,
    recordResId: Int,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    mainState: MainState,
    isRecordingState: Boolean,
    onRecordPageClick: () -> Unit,
    onCheckedSwitchVideoQualityChange: (ActionEvent) -> Unit,
    onCheckedAudioSourceChange: (ActionEvent) -> Unit,
    readVideoWithHighQuality: Boolean,
    readAudioSource: String,
    onStopShareClick: () -> Unit,
    onItemFileClick: (ActionEvent) -> Unit,
    onCameraIconClick: (ActionEvent) -> Unit,
    onClosePageClick: () -> Unit,
    dayTimeState: DayTimeState,
    enterToPictureInPicture: () -> Unit,
    onPengamatClick: (ActionEvent) -> Unit,
    rtmpUrl: String,
    onRtmpUrlChange: (ActionEvent) -> Unit,
    dataVideoFilesState: List<FileInfoDomain>,
    refreshVideoFiles: (ActionEvent) -> Unit,
    isStreamingState: Boolean,
    dissmissFileManagerScreen: (ActionEvent) -> Unit
) {
    val scope = rememberCoroutineScope()

    var isShareBtnClicked by remember { mutableStateOf(false) }
    val bitmapQrCode = mainState.bitmapQrCode
    var isSettingClicked by remember { mutableStateOf(false) }
    var isBroadCastClicked by remember { mutableStateOf(false) }
    var isPlayVideoPreview by remember { mutableStateOf(false) }
    var isItemVideoClicked by remember { mutableStateOf(false) }
    var isBtnShowQRClicked by remember { mutableStateOf(false) }
    var itemVideoFile by remember { mutableStateOf<File?>(null) }
    var fileDomain by remember { mutableStateOf(FileInfoDomain()) }
    var bitmapPreview by remember { mutableStateOf<Bitmap?>(createBitmap(1, 1)) }
    var rtmpPenyiarUrlConfirmationState by remember { mutableStateOf(false) }
    var rtmpPengamatUrlConfirmationState by remember { mutableStateOf(false) }

    var stateSecondPanel by remember { mutableStateOf(false) }
    val interactiveSource by remember {
        mutableStateOf(MutableInteractionSource())
    }
    val density = LocalDensity.current
    val contextCmp = LocalContext.current

    LaunchedEffect(Unit) {
        stateSecondPanel = true
    }

    Log.i("RecordPageScreen", "Root RecordPageScreen isRecordingState: $isRecordingState")

    LaunchedEffect(key1 = isRecordingState) {
        if (!isRecordingState) {
            refreshVideoFiles(ActionEvent.ActionRefreshDataVideoFiles)
            Log.i("RecordPageScreen", "FileInfoDomain: $dataVideoFilesState")
            Log.e("RecordPageScreen", "RecordPageScreen: scan list file video terpanggil")
            /*delay(3.seconds)
            isShareBtnClicked = true*/
        } else {
            Log.d("RecordPageScreen", "RecordPageScreen: LaunchedEffect isRecordingState = $isRecordingState")
        }
    }

    LaunchedEffect(
        mainState.recordAndCameraState.isShowManagerFile
    ) {
        Log.i(
            "RecordPageScreen",
            "RecordPageScreen: isShowManagerFile with delay => ${mainState.recordAndCameraState.isShowManagerFile}"
        )
        if (mainState.recordAndCameraState.isShowManagerFile) {
            delay(3.seconds)
            isShareBtnClicked = true
        }
    }

    val preloaderLottieComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(
            R.raw.background_record_anim
        )
    )

    val preloaderProgress by animateLottieCompositionAsState(
        composition = preloaderLottieComposition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true,
        reverseOnRepeat = true
    )

    /*LottieAnimation(
        composition = preloaderLottieComposition,
        progress = { preloaderProgress },
        modifier = modifier
            .fillMaxSize()
    )*/

    Image(
        painter = painterResource(backgroundResId),
        contentDescription = "Background",
        modifier = modifier
            .fillMaxSize(),
        contentScale = ContentScale.FillBounds
    )

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {

        Image(
            painter = painterResource(R.drawable.logo_sentuh),
            contentDescription = "Logo",
            modifier = modifier
                .align(Alignment.TopStart)
                .size(150.dp)
                .padding(start = 32.dp)
                .offset(y = (-30).dp)
        )

        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .offset(x = 50.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(recordResId),
                contentDescription = "Record",
                modifier = Modifier
                    .size(150.dp)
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
                    .width(200.dp)
            )

            SecondPanelRecord(
                modifier = modifier,
                isShareBtnClicked = isShareBtnClicked,
                isSettingClicked = isSettingClicked,
                isBroadCastClicked = isBroadCastClicked,
                onRecordIconClick = {
                    if (isStreamingState) {
                        Toast.makeText(
                            contextCmp,
                            "Matikan broadcast streaming terlebih dahulu",
                            Toast.LENGTH_LONG
                        ).show()
                        return@SecondPanelRecord
                    }
                    onRecordPageClick()
                    Log.i("RecordPageScreen", "isRecordingState => $isRecordingState")

                    /*scope.launch {
                        delay(5.seconds)
                        Log.i("RecordPageScreen", "RecordPageScreen: isRecordingState after delay => $isRecordingState")
                        if (isRecordingState) {
                            isShareBtnClicked = true
                        }
                    }*/
                },
                onShareIconClick = {
                    isShareBtnClicked = it
                },
                onSettingIconClick = {
                    isSettingClicked = it
                },
                onCameraIconClick = onCameraIconClick,
                onBroadcastIconClick = {
                    isBroadCastClicked = it
                },
                isRecording = isRecordingState,
                isCameraOn = mainState.recordAndCameraState.isCameraOn,
                enterToPictureInPicture = enterToPictureInPicture,
                context = context
            )
        }

        Image(
            painter = painterResource(R.drawable.close_ic_btn),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
                .size(50.dp)
                .clickable(
                    indication = null,
                    interactionSource = interactiveSource
                ) { onClosePageClick() },
            contentDescription = "Close",
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 32.dp, end = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = " ${dayTimeState.hour}:${if (dayTimeState.minute.toString().length < 2) "0${dayTimeState.minute}" else dayTimeState.minute}",
                modifier = Modifier,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )

            Text(
                text = "${dayTimeState.day}, ${dayTimeState.dateOfDay} ${dayTimeState.monthName} ${dayTimeState.year}",
                modifier = Modifier,
                color = Color.Black,
                fontSize = 18.sp
            )
        }

        if (isShareBtnClicked) {
            Dialog(
                onDismissRequest = {
                    dissmissFileManagerScreen(ActionEvent.ActionShowFileManagerScreen(false))
                    isShareBtnClicked = false
                    isItemVideoClicked = false
                },
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FileManagerScreen(
                        modifier = Modifier
                            .padding(horizontal = if (isItemVideoClicked) 0.dp else 50.dp)
                            .weight(1.2f),
                        files = dataVideoFilesState,
                        onItemFileClick = { fileInfoDomain ->
                            fileDomain = fileInfoDomain
                            itemVideoFile = fileDomain.path?.let { File(it) }
                            isItemVideoClicked = true

                            scope.launch(Dispatchers.Main) {
                                bitmapPreview = FileUtils.createVideoThumb(
                                    contextCmp,
                                    fileDomain.path?.toUri() ?: Uri.EMPTY
                                )
                            }
                        }
                    )

                    if (isItemVideoClicked) {
                        DetailFileManagerScreen(
                            modifier = Modifier
                                .weight(1f),
                            onClickShowQr = {
                                fileDomain.let {
                                    onItemFileClick(ActionEvent.ActionStartServer(it, contextCmp))
                                    isBtnShowQRClicked = !isBtnShowQRClicked
                                }
                            },
                            nameOfVideo = fileDomain.name ?: "none",
                            onCLickVideo = {
                                isPlayVideoPreview = true
                            },
                            onDismissRequest = {
                                isItemVideoClicked = false
                            },
                            bitmap = bitmapPreview ?: Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                        )
                    }
                }
            }
        }

        if (isPlayVideoPreview) {
            itemVideoFile?.let { file ->
                VideoPreviewDialog(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    videoFile = file,
                    onDismissRequest = {
                        isPlayVideoPreview = false
                    }
                )
            }
        }

        if (isBtnShowQRClicked) {
            QRCodeShareComponent(
                modifier = Modifier
                    .align(Alignment.Center),
                qrBitmap = bitmapQrCode,
                onStopShareClick = {
                    isBtnShowQRClicked = false
                    onStopShareClick()
                }
            )
        }

        if (isSettingClicked) {
            DialogSettingCard(
                modifier = Modifier
                    .align(Alignment.Center),
                onDismissRequest = {
                    isSettingClicked = false
                },
                onCheckedSwitchVideoQualityChange = onCheckedSwitchVideoQualityChange,
                onCheckedAudioSourceChange = onCheckedAudioSourceChange,
                videoWithHighQuality = readVideoWithHighQuality,
                audioSource = readAudioSource
            )
        }

        if (isBroadCastClicked) {
            LiveOptionChooseComponent(
                modifier = Modifier
                    .align(Alignment.Center),
                onLiveOptionClick = {
                    if (isRecordingState) {
                        Toast.makeText(
                            contextCmp,
                            "Matikan recording terlebih dahulu",
                            Toast.LENGTH_LONG
                        ).show()
                        isBroadCastClicked = false
                        return@LiveOptionChooseComponent
                    }
                    rtmpPenyiarUrlConfirmationState = true
                    isBroadCastClicked = false
                },
                onPengamatClick = {
                    rtmpPengamatUrlConfirmationState = true
                    isBroadCastClicked = false
                },
                onDissmissRequest = {
                    isBroadCastClicked = false
                },
                isStreaming = isStreamingState
            )
        }

        if (rtmpPenyiarUrlConfirmationState) {
            RtmpSetUrlComponent(
                rtmpUrlFromDataStore = rtmpUrl,
                onRtmpUrlChange = {
                    onRtmpUrlChange(it)
                },
                onDismissRequest = {
                    rtmpPenyiarUrlConfirmationState = false
                }
            )
        }

        if (rtmpPengamatUrlConfirmationState) {
            RtmpSetUrlComponent(
                rtmpUrlFromDataStore = rtmpUrl,
                onRtmpUrlChange = {
                    onPengamatClick(it)
                },
                onDismissRequest = {
                    rtmpPengamatUrlConfirmationState = false
                }
            )
        }
    }

    if (mainState.isLoading) {
        Dialog(
            onDismissRequest = {}
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(50.dp)
            )
        }
    }
}

@ExperimentalAnimationApi
fun addAnimation(duration: Int = 600): ContentTransform {
    return (slideInVertically(animationSpec = tween(durationMillis = duration)) { height -> height } + fadeIn(
        animationSpec = tween(durationMillis = duration)
    )).togetherWith(slideOutVertically(animationSpec = tween(durationMillis = duration)) { height -> height } + fadeOut(
        animationSpec = tween(durationMillis = duration)
    ))
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Composable
private fun SharedTransitionScope.RecordScreenPrev() {
    RecordTheme {
        RecordPageScreen(
            enterToPictureInPicture = { },
            onCheckedSwitchVideoQualityChange = { },
            onCheckedAudioSourceChange = { },
            onStopShareClick = { },
            onItemFileClick = { },
            mainState = MainState(),
            readVideoWithHighQuality = false,
            readAudioSource = "Default",
            onCameraIconClick = {},
            onClosePageClick = {},
            recordResId = R.drawable.record_ic_new,
            backgroundResId = R.drawable.bg_static,
            dayTimeState = DayTimeState("", "", 0, 0, 0, 0, 0),
            onRecordPageClick = { },
            context = LocalContext.current,
            isRecordingState = false,
            onPengamatClick = {},
            rtmpUrl = "",
            onRtmpUrlChange = {},
            dataVideoFilesState = emptyList(),
            refreshVideoFiles = {},
            isStreamingState = false,
            dissmissFileManagerScreen = {}
        )
    }
}