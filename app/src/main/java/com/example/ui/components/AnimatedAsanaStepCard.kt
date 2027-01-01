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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// आसनांचे प्रकार
enum class AsanaPoseType(
    val marathiTitle: String,
    val inhaleInstruction: String,
    val exhaleInstruction: String
) {
    TADASANA(
        marathiTitle = "ताडासन (Mountain Pose)",
        inhaleInstruction = "श्वास घेत दोन्ही हात वर न्या",
        exhaleInstruction = "श्वास सोडत हात हळूहळू खाली आणा"
    ),
    VRIKSHASANA(
        marathiTitle = "वृक्षासन (Tree Pose)",
        inhaleInstruction = "एक पाय गुडघ्यात वाकवून हात वर जोडा",
        exhaleInstruction = "संतुलन राखा आणि शांत श्वास घ्या"
    ),
    BHUJANGASANA(
        marathiTitle = "भुजंगासन (Cobra Pose)",
        inhaleInstruction = "श्वास घेत छाती आणि डोके वर उचला",
        exhaleInstruction = "श्वास सोडत हळूहळू जमिनीकडे या"
    )
}

@Composable
fun AnimatedAsanaStepCard(
    poseType: AsanaPoseType,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    // सतत लूपमध्ये चालणारे ४ सेकंदांचे स्मूथ ॲनिमेशन (GIF सारखे)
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

    // ॲनिमेशनच्या स्थितीनुसार मराठी सूचना बदलणे
    val currentInstruction = if (progress < 0.55f) {
        "🟢 ${poseType.inhaleInstruction}"
    } else {
        "🟠 ${poseType.exhaleInstruction}"
    }

    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // डाव्या बाजूला हलते ॲनिमेटेड आसन चित्र
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE8F3EE)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawBreathingAura(progress)
                    when (poseType) {
                        AsanaPoseType.TADASANA -> drawTadasana(progress)
                        AsanaPoseType.VRIKSHASANA -> drawVrikshasana(progress)
                        AsanaPoseType.BHUJANGASANA -> drawBhujangasana(progress)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // उजव्या बाजूला आसनाचे नाव आणि लाईव्ह स्टेप सूचना
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = poseType.marathiTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8F6F0)
                ) {
                    Text(
                        text = currentInstruction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2E5A44),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// मागील श्वासाचे वर्तुळ (Breathing Aura)
private fun DrawScope.drawBreathingAura(progress: Float) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = size.minDimension * 0.25f
    val pulseRadius = baseRadius + (size.minDimension * 0.16f * progress)
    drawCircle(
        color = Color(0xFF2E5A44).copy(alpha = 0.10f),
        radius = pulseRadius,
        center = center
    )
}

// १. ताडासन ॲनिमेशन: हात बाजूने वर जाऊन नमस्कार मुद्रेत येतात
private fun DrawScope.drawTadasana(progress: Float) {
    val sageColor = Color(0xFF2E5A44)
    val terracotta = Color(0xFFD97736)
    val strokeW = 7f

    val cx = size.width / 2f
    val headY = size.height * (0.28f - 0.02f * progress) // टाच उचलल्यामुळे किंचित वर
    val shoulderY = headY + size.height * 0.12f
    val hipY = shoulderY + size.height * 0.24f
    val footY = size.height * 0.88f

    // डोके
    drawCircle(color = terracotta, radius = 11f, center = Offset(cx, headY))

    // धड (Torso)
    drawLine(sageColor, Offset(cx, shoulderY - 8f), Offset(cx, hipY), strokeW, StrokeCap.Round)

    // पाय
    drawLine(sageColor, Offset(cx - 7f, hipY), Offset(cx - 9f, footY), strokeW, StrokeCap.Round)
    drawLine(sageColor, Offset(cx + 7f, hipY), Offset(cx + 9f, footY), strokeW, StrokeCap.Round)

    // हात फिरण्याचा कोन (खाली 75° पासून वर -80° पर्यंत)
    val armLength = size.height * 0.25f
    val angleDeg = 75f - (155f * progress)
    val angleRad = angleDeg * (PI / 180.0).toFloat()

    val leftHand = Offset(
        cx - 10f - cos(angleRad) * armLength,
        shoulderY + sin(angleRad) * armLength
    )
    val rightHand = Offset(
        cx + 10f + cos(angleRad) * armLength,
        shoulderY + sin(angleRad) * armLength
    )

    drawLine(sageColor, Offset(cx - 8f, shoulderY), leftHand, strokeW - 1f, StrokeCap.Round)
    drawLine(sageColor, Offset(cx + 8f, shoulderY), rightHand, strokeW - 1f, StrokeCap.Round)
}

// २. वृक्षासन ॲनिमेशन: एक पाय गुडघ्यात दुमडून हात वर जातात
private fun DrawScope.drawVrikshasana(progress: Float) {
    val sageColor = Color(0xFF2E5A44)
    val terracotta = Color(0xFFD97736)
    val strokeW = 7f

    val cx = size.width / 2f
    val headY = size.height * 0.27f
    val shoulderY = headY + size.height * 0.12f
    val hipY = shoulderY + size.height * 0.24f
    val footY = size.height * 0.88f

    drawCircle(color = terracotta, radius = 11f, center = Offset(cx, headY))
    drawLine(sageColor, Offset(cx, shoulderY - 8f), Offset(cx, hipY), strokeW, StrokeCap.Round)

    // डावा स्थिर पाय
    drawLine(sageColor, Offset(cx - 5f, hipY), Offset(cx - 5f, footY), strokeW, StrokeCap.Round)

    // उजवा पाय हळूहळू मांडीवर टेकणे
    val kneeX = cx + 6f + (22f * progress)
    val kneeY = hipY + (footY - hipY) * (0.55f - 0.12f * progress)
    val rightFootX = cx + 6f - (8f * progress)
    val rightFootY = footY - ((footY - hipY) * 0.52f * progress)

    drawLine(sageColor, Offset(cx + 5f, hipY), Offset(kneeX, kneeY), strokeW, StrokeCap.Round)
    drawLine(sageColor, Offset(kneeX, kneeY), Offset(rightFootX, rightFootY), strokeW, StrokeCap.Round)

    // हात वर नमस्कार मुद्रेत
    val armLength = size.height * 0.24f
    val angleDeg = 60f - (140f * progress)
    val angleRad = angleDeg * (PI / 180.0).toFloat()

    val leftHand = Offset(cx - 8f - cos(angleRad) * armLength, shoulderY + sin(angleRad) * armLength)
    val rightHand = Offset(cx + 8f + cos(angleRad) * armLength, shoulderY + sin(angleRad) * armLength)

    drawLine(sageColor, Offset(cx - 8f, shoulderY), leftHand, strokeW - 1f, StrokeCap.Round)
    drawLine(sageColor, Offset(cx + 8f, shoulderY), rightHand, strokeW - 1f, StrokeCap.Round)
}

// ३. भुजंगासन ॲनिमेशन: पोटावर झोपून छाती आणि डोके वर उचलणे
private fun DrawScope.drawBhujangasana(progress: Float) {
    val sageColor = Color(0xFF2E5A44)
    val terracotta = Color(0xFFD97736)
    val strokeW = 7f

    val groundY = size.height * 0.76f
    val footX = size.width * 0.16f
    val hipX = size.width * 0.48f
    val chestX = size.width * 0.72f
    val liftY = groundY - (size.height * 0.26f * progress)

    // योगा मॅट रेषा
    drawLine(
        color = sageColor.copy(alpha = 0.25f),
        start = Offset(size.width * 0.1f, groundY + 6f),
        end = Offset(size.width * 0.9f, groundY + 6f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )

    // पाय ते कंबर
    drawLine(sageColor, Offset(footX, groundY), Offset(hipX, groundY), strokeW, StrokeCap.Round)

    // पाठीचा कणा वक्र होऊन वर उचलणे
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

    // आधार देणारा हात
    drawLine(sageColor, Offset(chestX - 4f, liftY + 4f), Offset(chestX + 2f, groundY), strokeW - 1f, StrokeCap.Round)

    // डोके
    drawCircle(
        color = terracotta,
        radius = 10f,
        center = Offset(chestX + 8f, liftY - 12f)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F6F0)
@Composable
fun PreviewAnimatedAsanaSteps() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsanaPoseType.entries.forEach { pose ->
            AnimatedAsanaStepCard(poseType = pose)
        }
    }
}
