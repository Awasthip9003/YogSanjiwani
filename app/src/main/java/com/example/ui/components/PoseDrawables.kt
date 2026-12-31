package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.YogaAnimationType
/**
 * Photorealistic natural human studio frames filmed in the same warm sunlit yoga studio.
 */
@DrawableRes
fun poseHuman3DDrawableRes(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.TADASANA,
        YogaAnimationType.SURYA_NAMASKAR -> R.drawable.img_human3d_tadasana_1798197198379
        YogaAnimationType.ASANA_FLOW,
        YogaAnimationType.BACK_RELIEF -> R.drawable.img_human3d_bhujangasana_1798197200327
        YogaAnimationType.VAJRASANA -> R.drawable.img_human3d_vajrasana_1798197200556
        YogaAnimationType.KAPALBHATI -> R.drawable.img_human3d_pranayama_1798197199547
        YogaAnimationType.WARMUP,
        YogaAnimationType.SUKSHMA_VYAYAM -> R.drawable.img_instructor_warmup_1798359218296
        YogaAnimationType.MANDUKASANA -> R.drawable.img_human3d_mandukasana_1798197200821
        YogaAnimationType.PRANAYAMA -> R.drawable.img_human3d_pranayama_1798197199547
        YogaAnimationType.BHRAMARI -> R.drawable.img_human3d_bhramari_1798197238490
        YogaAnimationType.SHAVASANA -> R.drawable.img_human3d_shavasana_1798197237891
        YogaAnimationType.CHAIR_YOGA -> R.drawable.img_human3d_chair_yoga_1798197238551
    }
}

