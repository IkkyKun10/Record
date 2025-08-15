package org.riezki.record.main.presenter.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.constraintlayout.compose.ConstraintLayout
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import org.riezki.record.R
import org.riezki.record.main.presenter.event.ActionEvent
import org.riezki.record.main.presenter.state.DayTimeState
import org.riezki.record.main.presenter.ui.component.home.HomeOptionBtn
import org.riezki.record.ui.theme.PurpleSentuh

/**
 * @author riezky maisyar
 */

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.HomeScreen(
    modifier: Modifier = Modifier,
    @DrawableRes backgroundResId: Int,
    onDashboardPageClick: () -> Unit,
    onRecordPageClick: (Int) -> Unit,
    onHomeClick: () -> Unit,
    animateVisibilityScope: AnimatedVisibilityScope,
    isScreenSaverOn: Boolean = false,
    onClickSwitchScreenSaver: (ActionEvent) -> Unit,
    onClickSaveSettingCms: (ActionEvent) -> Unit,
    dataSettingCms: Triple<String, String, String>,
    dayTimeState: DayTimeState,
    onDoneInputDelay: (ActionEvent) -> Unit,
    onGetUpdateApk: (ActionEvent) -> Unit,
    onGetRequestLoginAndRegisterCms: (ActionEvent) -> Unit,
    isLoadingApp: Boolean,
    urlUpdateApk: String,
    onUrlUpdateApkChange: (ActionEvent) -> Unit,
    deviceName: String,
    onDeviceNameChange: (ActionEvent) -> Unit,
    delayContentCms: String,
    usernameCms: String,
    onCameraClickShow: () -> Unit,
    webSocketUrl: String
) {
    val context = LocalContext.current
    var isSettingCmsClicked by remember { mutableStateOf(false) }


    val preloaderLottieComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(
            R.raw.background_record_anim2
        )
    )

    val preloaderProgress by animateLottieCompositionAsState(
        composition = preloaderLottieComposition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true,
        reverseOnRepeat = true
    )

    LottieAnimation(
        composition = preloaderLottieComposition,
        progress = { preloaderProgress },
        modifier = modifier
            .fillMaxSize()
    )

//    Image(
//        painter = painterResource(backgroundResId),
//        contentDescription = "Background",
//        modifier = modifier
//            .fillMaxSize(),
//        contentScale = ContentScale.FillBounds
//    )

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        HomeOptionBtn(
            modifier = modifier
                .align(Alignment.Center)
                .padding(end = 16.dp),
            onDashboardPageClick = onDashboardPageClick,
            onRecordPageClick = onRecordPageClick,
            animatedVisibilityScope = animateVisibilityScope
        )

        Image(
            painter = painterResource(R.drawable.logo_sentuh),
            contentDescription = "Logo",
            modifier = modifier
                .align(Alignment.TopStart)
                .size(150.dp)
                .padding(start = 32.dp)
                .offset(y = (-30).dp)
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
                fontSize = 14.sp
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp, start = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        isSettingCmsClicked = !isSettingCmsClicked
                    }
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PurpleSentuh)
                        .size(30.dp)
                        .clickable {

                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Play",
                        modifier = Modifier
                            .size(25.dp)
                            .padding(4.dp),
                        colorFilter = ColorFilter.tint(Color.White),
                        alignment = Alignment.Center
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PurpleSentuh)
                        .size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Setting",
                        modifier = Modifier
                            .size(25.dp)
                            .padding(4.dp),
                        colorFilter = ColorFilter.tint(Color.White),
                        alignment = Alignment.Center
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "CMS Config",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .align(Alignment.CenterVertically),
                    fontFamily = FontFamily(
                        Font(R.font.poppins, weight = FontWeight.ExtraBold)
                    )
                )
            }
            Spacer(Modifier.width(12.dp))
            Row(
                modifier = Modifier
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        onHomeClick()
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.home_ic_new),
                    contentDescription = "Home",
                    modifier = Modifier
                        .size(50.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Home",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .align(Alignment.CenterVertically),
                    fontFamily = FontFamily(
                        Font(R.font.poppins)
                    )
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        onCameraClickShow()
                    }
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PurpleSentuh)
                        .size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = "Camera",
                        modifier = Modifier
                            .size(25.dp)
                            .padding(4.dp),
                        colorFilter = ColorFilter.tint(Color.White),
                        alignment = Alignment.Center
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Camera",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .align(Alignment.CenterVertically),
                    fontFamily = FontFamily(
                        Font(R.font.poppins, weight = FontWeight.ExtraBold)
                    )
                )
            }
        }

//        if (isSettingCmsClicked) {
//            SettingCms(
//                modifier = Modifier,
//                onDismissRequest = {
//                    isSettingCmsClicked = false
//                },
//                onClickSwitchScreenSaver = onClickSwitchScreenSaver,
//                checked = isScreenSaverOn,
//                urlHost = dataSettingCms.first,
//                webSocketUrl = webSocketUrl,
//                onClickSave = onClickSaveSettingCms,
//                onDoneInputDelay = onDoneInputDelay,
//                onGetUpdateApk = onGetUpdateApk,
//                onGetRequestLoginAndRegisterCms = onGetRequestLoginAndRegisterCms,
//                urlUpdateApk = urlUpdateApk,
//                onUrlUpdateApkChange = onUrlUpdateApkChange,
//                deviceName = deviceName,
//                onDeviceNameChange = onDeviceNameChange,
//                delayContentCms = delayContentCms,
//                usernameCms = usernameCms
//            )
//
//        }
        if (isLoadingApp) {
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
    }
}