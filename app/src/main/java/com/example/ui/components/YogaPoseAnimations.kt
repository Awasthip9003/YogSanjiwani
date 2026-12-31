package com.example.ui.components

import android.os.Build
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.data.YogaAnimationType
@RawRes
fun poseGifRawRes(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.WARMUP -> R.raw.pose_warmup
        YogaAnimationType.TADASANA -> R.raw.pose_surya
        YogaAnimationType.SURYA_NAMASKAR -> R.raw.pose_surya
        YogaAnimationType.ASANA_FLOW -> R.raw.pose_bhujanga
        YogaAnimationType.VAJRASANA -> R.raw.pose_warmup
        YogaAnimationType.BACK_RELIEF -> R.raw.pose_bhujanga
        YogaAnimationType.PRANAYAMA -> R.raw.pose_pranayama
        YogaAnimationType.MANDUKASANA -> R.raw.pose_warmup
        YogaAnimationType.CHAIR_YOGA -> R.raw.pose_warmup
        YogaAnimationType.SHAVASANA -> R.raw.pose_shavasana
        YogaAnimationType.KAPALBHATI -> R.raw.pose_pranayama
        YogaAnimationType.BHRAMARI -> R.raw.pose_pranayama
        YogaAnimationType.SUKSHMA_VYAYAM -> R.raw.pose_warmup
    }
}

@RawRes
fun lottieRawForPose(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.WARMUP -> R.raw.lottie_pose_rise
        YogaAnimationType.TADASANA -> R.raw.lottie_pose_rise
        YogaAnimationType.SURYA_NAMASKAR -> R.raw.lottie_pose_rise
        YogaAnimationType.ASANA_FLOW -> R.raw.lottie_pose_wave
        YogaAnimationType.VAJRASANA -> R.raw.lottie_pose_balance
        YogaAnimationType.BACK_RELIEF -> R.raw.lottie_pose_wave
        YogaAnimationType.PRANAYAMA -> R.raw.lottie_breathing_lotus
        YogaAnimationType.MANDUKASANA -> R.raw.lottie_pose_balance
        YogaAnimationType.CHAIR_YOGA -> R.raw.lottie_pose_balance
        YogaAnimationType.SHAVASANA -> R.raw.lottie_pose_rest
        YogaAnimationType.KAPALBHATI -> R.raw.lottie_pose_wave
        YogaAnimationType.BHRAMARI -> R.raw.lottie_breathing_lotus
        YogaAnimationType.SUKSHMA_VYAYAM -> R.raw.lottie_pose_rise
    }
}

/**
 * Natural human sunlit studio thumbnail drawable for Home cards and previews.
 */
fun poseDrawableRes(animationType: YogaAnimationType): Int = poseHuman3DDrawableRes(animationType)


/**
 * Renders a bundled offline Lottie JSON animation using Airbnb Lottie Compose.
 */
@Composable
fun LottieYogaAnimation(
    @RawRes lottieRes: Int,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    alpha: Float = 0.72f,
    speed: Float = 1.0f
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isPlaying,
        iterations = LottieConstants.IterateForever,
        speed = speed
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.alpha(alpha)
    )
}

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}

