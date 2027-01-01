package com.example.ui.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.ui.theme.yogColors
import kotlinx.coroutines.delay

// शरीराच्या मुख्य जॉईंट्सचे कोऑर्डिनेट्स (0f ते 1f या नॉर्मल स्केलवर)
data class BodyPose(
    val head: Offset,
    val shoulder: Offset,
    val elbow: Offset,
    val hand: Offset,
    val hip: Offset,
    val knee: Offset,
    val ankle: Offset,
    val backKnee: Offset? = null, // अश्वसंचालनासन व पर्वतासन यासाठी दुसरा पाय
    val backAnkle: Offset? = null
)

// दोन आसनांमध्ये स्मूथ हालचाल (Interpolation) करण्यासाठी फंक्शन
fun lerpPose(start: BodyPose, end: BodyPose, fraction: Float): BodyPose {
    fun lerpOffset(a: Offset, b: Offset): Offset = Offset(
        x = a.x + (b.x - a.x) * fraction,
        y = a.y + (b.y - a.y) * fraction
    )
    val startBackKnee = start.backKnee ?: start.knee
    val endBackKnee = end.backKnee ?: end.knee
    val startBackAnkle = start.backAnkle ?: start.ankle
    val endBackAnkle = end.backAnkle ?: end.ankle

    return BodyPose(
        head = lerpOffset(start.head, end.head),
        shoulder = lerpOffset(start.shoulder, end.shoulder),
        elbow = lerpOffset(start.elbow, end.elbow),
        hand = lerpOffset(start.hand, end.hand),
        hip = lerpOffset(start.hip, end.hip),
        knee = lerpOffset(start.knee, end.knee),
        ankle = lerpOffset(start.ankle, end.ankle),
        backKnee = lerpOffset(startBackKnee, endBackKnee),
        backAnkle = lerpOffset(startBackAnkle, endBackAnkle)
    )
}

data class SuryaStep(
    val stepNumber: Int,
    val nameMr: String,
    val nameHi: String,
    val nameEn: String,
    val mantra: String,
    val breathMr: String,
    val breathHi: String,
    val breathEn: String,
    val pose: BodyPose
) {
    fun name(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> nameMr
        AppLanguage.HINDI -> nameHi
        AppLanguage.ENGLISH -> nameEn
    }

    fun breath(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> breathMr
        AppLanguage.HINDI -> breathHi
        AppLanguage.ENGLISH -> breathEn
    }
}

// सूर्यनमस्काराच्या १२ स्टेप्सचा डेटा
val suryaNamaskarSteps = listOf(
    SuryaStep(
        1, "१. प्रणामासन", "१. प्रणामासन", "1. Pranamasana", "ॐ मित्राय नमः",
        "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale",
        BodyPose(
            head = Offset(0.50f, 0.22f), shoulder = Offset(0.50f, 0.32f),
            elbow = Offset(0.54f, 0.44f), hand = Offset(0.58f, 0.36f),
            hip = Offset(0.50f, 0.54f), knee = Offset(0.50f, 0.72f), ankle = Offset(0.50f, 0.88f)
        )
    ),
    SuryaStep(
        2, "२. हस्तउत्तानासन", "२. हस्तउत्तानासन", "2. Hasta Uttanasana", "ॐ रवये नमः",
        "श्वास आत घ्या", "सांस अंदर लें", "Inhale",
        BodyPose(
            head = Offset(0.45f, 0.24f), shoulder = Offset(0.47f, 0.33f),
            elbow = Offset(0.41f, 0.21f), hand = Offset(0.36f, 0.11f),
            hip = Offset(0.52f, 0.54f), knee = Offset(0.51f, 0.72f), ankle = Offset(0.50f, 0.88f)
        )
    ),
    SuryaStep(
        3, "३. पादहस्तासन", "३. पादहस्तासन", "3. Padahastasana", "ॐ सूर्याय नमः",
        "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale",
        BodyPose(
            head = Offset(0.58f, 0.68f), shoulder = Offset(0.57f, 0.60f),
            elbow = Offset(0.56f, 0.74f), hand = Offset(0.55f, 0.88f),
            hip = Offset(0.48f, 0.52f), knee = Offset(0.49f, 0.70f), ankle = Offset(0.50f, 0.88f)
        )
    ),
    SuryaStep(
        4, "४. अश्वसंचालनासन", "४. अश्वसंचालनासन", "4. Ashwa Sanchalanasana", "ॐ भानवे नमः",
        "श्वास आत घ्या", "सांस अंदर लें", "Inhale",
        BodyPose(
            head = Offset(0.68f, 0.46f), shoulder = Offset(0.64f, 0.55f),
            elbow = Offset(0.64f, 0.72f), hand = Offset(0.64f, 0.88f),
            hip = Offset(0.50f, 0.68f), knee = Offset(0.66f, 0.68f), ankle = Offset(0.66f, 0.88f),
            backKnee = Offset(0.35f, 0.86f), backAnkle = Offset(0.20f, 0.88f)
        )
    ),
    SuryaStep(
        5, "५. पर्वतासन", "५. पर्वतासन", "5. Parvatasana", "ॐ खगाय नमः",
        "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale",
        BodyPose(
            head = Offset(0.62f, 0.62f), shoulder = Offset(0.66f, 0.68f),
            elbow = Offset(0.73f, 0.78f), hand = Offset(0.78f, 0.88f),
            hip = Offset(0.50f, 0.45f), knee = Offset(0.36f, 0.67f), ankle = Offset(0.24f, 0.88f)
        )
    ),
    SuryaStep(
        6, "६. अष्टांग नमस्कार", "६. अष्टांग नमस्कार", "6. Ashtanga Namaskara", "ॐ पूष्णे नमः",
        "श्वास रोखून धरा", "सांस रोकें", "Hold breath",
        BodyPose(
            head = Offset(0.76f, 0.83f), shoulder = Offset(0.68f, 0.85f),
            elbow = Offset(0.64f, 0.76f), hand = Offset(0.68f, 0.88f),
            hip = Offset(0.50f, 0.74f), knee = Offset(0.38f, 0.87f), ankle = Offset(0.22f, 0.88f)
        )
    ),
    SuryaStep(
        7, "७. भुजंगासन", "७. भुजंगासन", "7. Bhujangasana", "ॐ हिरण्यगर्भाय नमः",
        "श्वास आत घ्या", "सांस अंदर लें", "Inhale",
        BodyPose(
            head = Offset(0.75f, 0.48f), shoulder = Offset(0.70f, 0.58f),
            elbow = Offset(0.70f, 0.73f), hand = Offset(0.71f, 0.88f),
            hip = Offset(0.48f, 0.85f), knee = Offset(0.33f, 0.86f), ankle = Offset(0.18f, 0.88f)
        )
    ),
    SuryaStep(
        8, "८. पर्वतासन", "८. पर्वतासन", "8. Parvatasana", "ॐ मरीचये नमः",
        "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale",
        BodyPose(
            head = Offset(0.62f, 0.62f), shoulder = Offset(0.66f, 0.68f),
            elbow = Offset(0.73f, 0.78f), hand = Offset(0.78f, 0.88f),
            hip = Offset(0.50f, 0.45f), knee = Offset(0.36f, 0.67f), ankle = Offset(0.24f, 0.88f)
        )
    ),
    SuryaStep(
        9, "९. अश्वसंचालनासन", "९. अश्वसंचालनासन", "9. Ashwa Sanchalanasana", "ॐ आदित्याय नमः",
        "श्वास आत घ्या", "सांस अंदर लें", "Inhale",
        BodyPose(
            head = Offset(0.68f, 0.46f), shoulder = Offset(0.64f, 0.55f),
            elbow = Offset(0.64f, 0.72f), hand = Offset(0.64f, 0.88f),
            hip = Offset(0.50f, 0.68f), knee = Offset(0.66f, 0.68f), ankle = Offset(0.66f, 0.88f),
            backKnee = Offset(0.35f, 0.86f), backAnkle = Offset(0.20f, 0.88f)
        )
    ),
    SuryaStep(
        10, "१०. पादहस्तासन", "१०. पादहस्तासन", "10. Padahastasana", "ॐ सवित्रे नमः",
        "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale",
        BodyPose(
            head = Offset(0.58f, 0.68f), shoulder = Offset(0.57f, 0.60f),
            elbow = Offset(0.56f, 0.74f), hand = Offset(0.55f, 0.88f),
            hip = Offset(0.48f, 0.52f), knee = Offset(0.49f, 0.70f), ankle = Offset(0.50f, 0.88f)
        )
    ),
    SuryaStep(
        11, "११. हस्तउत्तानासन", "११. हस्तउत्तानासन", "11. Hasta Uttanasana", "ॐ अर्काय नमः",
        "श्वास आत घ्या", "सांस अंदर लें", "Inhale",
        BodyPose(
            head = Offset(0.45f, 0.24f), shoulder = Offset(0.47f, 0.33f),
            elbow = Offset(0.41f, 0.21f), hand = Offset(0.36f, 0.11f),
            hip = Offset(0.52f, 0.54f), knee = Offset(0.51f, 0.72f), ankle = Offset(0.50f, 0.88f)
        )
    ),
    SuryaStep(
        12, "१२. प्रणामासन", "१२. प्रणामासन", "12. Pranamasana", "ॐ भास्कराय नमः",
        "श्वास बाहेर सोडा", "सांस बाहर छोड़ें", "Exhale",
        BodyPose(
            head = Offset(0.50f, 0.22f), shoulder = Offset(0.50f, 0.32f),
            elbow = Offset(0.54f, 0.44f), hand = Offset(0.58f, 0.36f),
            hip = Offset(0.50f, 0.54f), knee = Offset(0.50f, 0.72f), ankle = Offset(0.50f, 0.88f)
        )
    )
)

@Composable
fun SuryaNamaskarAnimatedPlayer(
    modifier: Modifier = Modifier,
    language: AppLanguage = AppLanguage.MARATHI,
    autoPlay: Boolean = true,
    showControls: Boolean = true
) {
    val c = yogColors
    var currentIndex by remember { mutableIntStateOf(0) }
    var previousIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(autoPlay) }

    LaunchedEffect(autoPlay) {
        isPlaying = autoPlay
    }

    // दर ३.५ सेकंदांनी आपोआप पुढची स्टेप बदलणे
    LaunchedEffect(isPlaying, currentIndex) {
        if (isPlaying) {
            delay(3500L)
            previousIndex = currentIndex
            currentIndex = (currentIndex + 1) % suryaNamaskarSteps.size
        }
    }

    // एका स्टेपमधून दुसऱ्या स्टेपमध्ये स्मूथ संक्रमण (1.1 सेकंद)
    val transitionProgress = remember { Animatable(1f) }
    LaunchedEffect(currentIndex) {
        transitionProgress.snapTo(0f)
        transitionProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
        )
    }

    // श्वासाचे सौम्य स्पंदन (Breathing Halo)
    val infiniteTransition = rememberInfiniteTransition(label = "sun_aura")
    val sunPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val activeStep = suryaNamaskarSteps[currentIndex]
    val interpolatedPose = remember(currentIndex, transitionProgress.value) {
        lerpPose(
            suryaNamaskarSteps[previousIndex].pose,
            activeStep.pose,
            transitionProgress.value
        )
    }

    val title = when (language) {
        AppLanguage.MARATHI -> "सूर्यनमस्कार सराव"
        AppLanguage.HINDI -> "सूर्यनमस्कार अभ्यास"
        AppLanguage.ENGLISH -> "Surya Namaskar Practice"
    }
    val stepLabel = when (language) {
        AppLanguage.MARATHI -> "पायरी ${activeStep.stepNumber} / १२"
        AppLanguage.HINDI -> "चरण ${activeStep.stepNumber} / १२"
        AppLanguage.ENGLISH -> "Step ${activeStep.stepNumber} / 12"
    }

    if (!showControls) {
        Box(
            modifier = modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(c.sandWarm, c.primary.copy(alpha = 0.08f))
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawSuryaScene(interpolatedPose, sunPulse, c.primary, c.peach)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.card.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = stepLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.peach,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.18f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = activeStep.name(language),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${activeStep.mantra}  •  🌬️ ${activeStep.breath(language)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = c.card),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = c.peach.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = stepLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.peach,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = (currentIndex + 1) / 12f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = c.primary,
                    trackColor = c.primary.copy(alpha = 0.12f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(c.sandWarm, c.primary.copy(alpha = 0.08f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawSuryaScene(interpolatedPose, sunPulse, c.primary, c.peach)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = activeStep.name(language),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = activeStep.mantra,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.peach,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.cardElevated
                ) {
                    Text(
                        text = "🌬️ ${activeStep.breath(language)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = c.inkPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    IconButton(
                        onClick = {
                            previousIndex = currentIndex
                            currentIndex = if (currentIndex == 0) 11 else currentIndex - 1
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(c.cardElevated, CircleShape)
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = c.primary)
                    }

                    Button(
                        onClick = { isPlaying = !isPlaying },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = c.peach),
                        modifier = Modifier.size(58.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            previousIndex = currentIndex
                            currentIndex = (currentIndex + 1) % 12
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(c.cardElevated, CircleShape)
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = c.primary)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSuryaScene(pose: BodyPose, sunPulse: Float, sage: Color, saffron: Color) {
    val w = size.width
    val h = size.height
    fun pt(o: Offset) = Offset(o.x * w, o.y * h)

    // उगवत्या सूर्याचे वर्तुळ (Sun Backdrop)
    drawCircle(
        color = saffron.copy(alpha = 0.14f),
        radius = (h * 0.24f) * sunPulse,
        center = Offset(w * 0.80f, h * 0.26f)
    )
    drawCircle(
        color = saffron.copy(alpha = 0.28f),
        radius = (h * 0.14f) * sunPulse,
        center = Offset(w * 0.80f, h * 0.26f)
    )

    // योगा मॅट
    drawLine(
        color = sage.copy(alpha = 0.28f),
        start = Offset(w * 0.12f, h * 0.89f),
        end = Offset(w * 0.88f, h * 0.89f),
        strokeWidth = 7f,
        cap = StrokeCap.Round
    )

    // मागील पाय (अश्वसंचालनासनसाठी)
    if (pose.backKnee != null && pose.backAnkle != null) {
        val backLegColor = sage.copy(alpha = 0.65f)
        drawLine(backLegColor, pt(pose.hip), pt(pose.backKnee), 11f, StrokeCap.Round)
        drawLine(backLegColor, pt(pose.backKnee), pt(pose.backAnkle), 11f, StrokeCap.Round)
    }

    // मुख्य पाय
    drawLine(sage, pt(pose.hip), pt(pose.knee), 12f, StrokeCap.Round)
    drawLine(sage, pt(pose.knee), pt(pose.ankle), 12f, StrokeCap.Round)

    // पाठीचा कणा / धड
    drawLine(sage, pt(pose.shoulder), pt(pose.hip), 14f, StrokeCap.Round)

    // हात
    drawLine(sage, pt(pose.shoulder), pt(pose.elbow), 10f, StrokeCap.Round)
    drawLine(sage, pt(pose.elbow), pt(pose.hand), 10f, StrokeCap.Round)

    // डोके
    drawCircle(color = saffron, radius = 16f, center = pt(pose.head))
}
