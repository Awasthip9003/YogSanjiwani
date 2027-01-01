package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.ui.theme.yogColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AsanaPoseType(
    val id: String,
    val marathiTitle: String,
    val hindiTitle: String,
    val englishTitle: String,
    val inhaleMr: String,
    val inhaleHi: String,
    val inhaleEn: String,
    val exhaleMr: String,
    val exhaleHi: String,
    val exhaleEn: String
) {
    TADASANA(
        id = "tadasana",
        marathiTitle = "ताडासन (Mountain Pose)",
        hindiTitle = "ताड़ासन (Mountain Pose)",
        englishTitle = "Tadasana (Mountain Pose)",
        inhaleMr = "श्वास घेत दोन्ही हात वर न्या",
        inhaleHi = "सांस लेते हुए दोनों हाथ ऊपर उठाएं",
        inhaleEn = "Inhale and raise both arms up",
        exhaleMr = "श्वास सोडत हात हळूहळू खाली आणा",
        exhaleHi = "सांस छोड़ते हुए हाथ धीरे नीचे लाएं",
        exhaleEn = "Exhale and lower arms slowly"
    ),
    VRIKSHASANA(
        id = "vrikshasana",
        marathiTitle = "वृक्षासन (Tree Pose)",
        hindiTitle = "वृक्षासन (Tree Pose)",
        englishTitle = "Vrikshasana (Tree Pose)",
        inhaleMr = "एक पाय गुडघ्यात वाकवून हात वर जोडा",
        inhaleHi = "एक पैर मोड़कर हाथ ऊपर जोड़ें",
        inhaleEn = "Bend one leg and join hands above",
        exhaleMr = "संतुलन राखा आणि शांत श्वास घ्या",
        exhaleHi = "संतुलन रखें और शांत सांस लें",
        exhaleEn = "Hold balance and breathe calmly"
    ),
    BHUJANGASANA(
        id = "bhujangasana",
        marathiTitle = "भुजंगासन (Cobra Pose)",
        hindiTitle = "भुजंगासन (Cobra Pose)",
        englishTitle = "Bhujangasana (Cobra Pose)",
        inhaleMr = "श्वास घेत छाती आणि डोके वर उचला",
        inhaleHi = "सांस लेते हुए छाती और सिर ऊपर उठाएं",
        inhaleEn = "Inhale and lift chest and head",
        exhaleMr = "श्वास सोडत हळूहळू जमिनीकडे या",
        exhaleHi = "सांस छोड़ते हुए धीरे नीचे आएं",
        exhaleEn = "Exhale and lower down gently"
    );

    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> marathiTitle
        AppLanguage.HINDI -> hindiTitle
        AppLanguage.ENGLISH -> englishTitle
    }

    fun inhale(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> inhaleMr
        AppLanguage.HINDI -> inhaleHi
        AppLanguage.ENGLISH -> inhaleEn
    }

    fun exhale(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> exhaleMr
        AppLanguage.HINDI -> exhaleHi
        AppLanguage.ENGLISH -> exhaleEn
    }

    companion object {
        fun fromStepId(id: String): AsanaPoseType? = entries.firstOrNull { it.id == id }
    }
}

@Composable
fun AnimatedAsanaStepCard(
    poseType: AsanaPoseType,
    language: AppLanguage = AppLanguage.MARATHI,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val c = yogColors
    val infiniteTransition = rememberInfiniteTransition(label = "yoga_loop")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_progress"
    )

    val currentInstruction = if (progress < 0.55f) {
        "🟢 ${poseType.inhale(language)}"
    } else {
        "🟠 ${poseType.exhale(language)}"
    }

    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = c.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawBreathingAura(progress, c.primary)
                    when (poseType) {
                        AsanaPoseType.TADASANA -> drawTadasana(progress, c.primary, c.peach)
                        AsanaPoseType.VRIKSHASANA -> drawVrikshasana(progress, c.primary, c.peach)
                        AsanaPoseType.BHUJANGASANA -> drawBhujangasana(progress, c.primary, c.peach)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = poseType.title(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = c.cardElevated
                ) {
                    Text(
                        text = currentInstruction,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = c.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawBreathingAura(progress: Float, accent: Color) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = size.minDimension * 0.25f
    val pulseRadius = baseRadius + (size.minDimension * 0.16f * progress)
    drawCircle(
        color = accent.copy(alpha = 0.10f),
        radius = pulseRadius,
        center = center
    )
}

private fun DrawScope.drawTadasana(progress: Float, sageColor: Color, terracotta: Color) {
    val strokeW = 7f
    val cx = size.width / 2f
    val headY = size.height * (0.28f - 0.02f * progress)
    val shoulderY = headY + size.height * 0.12f
    val hipY = shoulderY + size.height * 0.24f
    val footY = size.height * 0.88f

    drawCircle(color = terracotta, radius = 11f, center = Offset(cx, headY))
    drawLine(sageColor, Offset(cx, shoulderY - 8f), Offset(cx, hipY), strokeW, StrokeCap.Round)
    drawLine(sageColor, Offset(cx - 7f, hipY), Offset(cx - 9f, footY), strokeW, StrokeCap.Round)
    drawLine(sageColor, Offset(cx + 7f, hipY), Offset(cx + 9f, footY), strokeW, StrokeCap.Round)

    val armLength = size.height * 0.25f
    val angleDeg = 75f - (155f * progress)
    val angleRad = angleDeg * (PI / 180.0).toFloat()

    val leftHand = Offset(cx - 10f - cos(angleRad) * armLength, shoulderY + sin(angleRad) * armLength)
    val rightHand = Offset(cx + 10f + cos(angleRad) * armLength, shoulderY + sin(angleRad) * armLength)

    drawLine(sageColor, Offset(cx - 8f, shoulderY), leftHand, strokeW - 1f, StrokeCap.Round)
    drawLine(sageColor, Offset(cx + 8f, shoulderY), rightHand, strokeW - 1f, StrokeCap.Round)
}

private fun DrawScope.drawVrikshasana(progress: Float, sageColor: Color, terracotta: Color) {
    val strokeW = 7f
    val cx = size.width / 2f
    val headY = size.height * 0.27f
    val shoulderY = headY + size.height * 0.12f
    val hipY = shoulderY + size.height * 0.24f
    val footY = size.height * 0.88f

    drawCircle(color = terracotta, radius = 11f, center = Offset(cx, headY))
    drawLine(sageColor, Offset(cx, shoulderY - 8f), Offset(cx, hipY), strokeW, StrokeCap.Round)
    drawLine(sageColor, Offset(cx - 5f, hipY), Offset(cx - 5f, footY), strokeW, StrokeCap.Round)

    val kneeX = cx + 6f + (22f * progress)
    val kneeY = hipY + (footY - hipY) * (0.55f - 0.12f * progress)
    val rightFootX = cx + 6f - (8f * progress)
    val rightFootY = footY - ((footY - hipY) * 0.52f * progress)

    drawLine(sageColor, Offset(cx + 5f, hipY), Offset(kneeX, kneeY), strokeW, StrokeCap.Round)
    drawLine(sageColor, Offset(kneeX, kneeY), Offset(rightFootX, rightFootY), strokeW, StrokeCap.Round)

    val armLength = size.height * 0.24f
    val angleDeg = 60f - (140f * progress)
    val angleRad = angleDeg * (PI / 180.0).toFloat()

    val leftHand = Offset(cx - 8f - cos(angleRad) * armLength, shoulderY + sin(angleRad) * armLength)
    val rightHand = Offset(cx + 8f + cos(angleRad) * armLength, shoulderY + sin(angleRad) * armLength)

    drawLine(sageColor, Offset(cx - 8f, shoulderY), leftHand, strokeW - 1f, StrokeCap.Round)
    drawLine(sageColor, Offset(cx + 8f, shoulderY), rightHand, strokeW - 1f, StrokeCap.Round)
}

private fun DrawScope.drawBhujangasana(progress: Float, sageColor: Color, terracotta: Color) {
    val strokeW = 7f
    val groundY = size.height * 0.76f
    val footX = size.width * 0.16f
    val hipX = size.width * 0.48f
    val chestX = size.width * 0.72f
    val liftY = groundY - (size.height * 0.26f * progress)

    drawLine(
        color = sageColor.copy(alpha = 0.25f),
        start = Offset(size.width * 0.1f, groundY + 6f),
        end = Offset(size.width * 0.9f, groundY + 6f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )

    drawLine(sageColor, Offset(footX, groundY), Offset(hipX, groundY), strokeW, StrokeCap.Round)

    val spinePath = Path().apply {
        moveTo(hipX, groundY)
        quadraticTo(
            x1 = (hipX + chestX) / 2f,
            y1 = groundY,
            x2 = chestX,
            y2 = liftY
        )
    }
    drawPath(spinePath, color = sageColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
    drawLine(sageColor, Offset(chestX - 4f, liftY + 4f), Offset(chestX + 2f, groundY), strokeW - 1f, StrokeCap.Round)
    drawCircle(color = terracotta, radius = 10f, center = Offset(chestX + 8f, liftY - 12f))
}
