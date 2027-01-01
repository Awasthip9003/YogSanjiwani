package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.yogColors
import kotlinx.coroutines.delay

enum class AnimationSpeed(val label: String, val delayMs: Long) {
    SLOW("संथ (४ से.)", 4000L),
    MEDIUM("मध्यम (२.५ से.)", 2500L),
    FAST("जलद (१.२ से.)", 1200L)
}

private val SuryaStepNames = listOf(
    "१. प्रणामासन • श्वास बाहेर",
    "२. हस्तउत्तानासन • श्वास आत",
    "३. पादहस्तासन • श्वास बाहेर",
    "४. अश्वसंचालनासन • श्वास आत",
    "५. पर्वतासन • श्वास बाहेर",
    "६. अष्टांग नमस्कार • श्वास रोखून धरा",
    "७. भुजंगासन • श्वास आत",
    "८. पर्वतासन • श्वास बाहेर",
    "९. अश्वसंचालनासन • श्वास आत",
    "१०. पादहस्तासन • श्वास बाहेर",
    "११. हस्तउत्तानासन • श्वास आत",
    "१२. प्रणामासन • श्वास बाहेर"
)

/**
 * Frame-by-frame Surya Namaskar sprite-sheet player.
 *
 * The supplied sheet is a 4x3 grid (12 steps) with a title header on top.
 *
 * @param isPlaying when non-null, playback is driven externally (e.g. the
 *   session play/pause state). When null the component manages its own state
 *   and shows its own transport controls.
 * @param showChrome when false, renders only the cropped frame filling the
 *   given [modifier] — intended for embedding inside the player stage.
 */
@Composable
fun SuryaSpriteGifAnimator(
    @DrawableRes spriteSheetResId: Int,
    modifier: Modifier = Modifier,
    isPlaying: Boolean? = null,
    showChrome: Boolean = true
) {
    val c = yogColors
    val spriteSheet = ImageBitmap.imageResource(id = spriteSheetResId)

    // सौम्य श्वासाची हालचाल (Ken Burns-style zoom) जेणेकरून फ्रेम स्थिर वाटणार नाही
    val breathTransition = rememberInfiniteTransition(label = "surya_sprite_breath")
    val breathZoom by breathTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "surya_sprite_zoom"
    )

    var currentStep by remember { mutableIntStateOf(0) } // 0 ते 11 (एकूण १२ पायऱ्या)
    var internalPlaying by remember { mutableStateOf(true) }
    var selectedSpeed by remember { mutableStateOf(AnimationSpeed.MEDIUM) }
    val playing = isPlaying ?: internalPlaying

    // निवडलेल्या वेगानुसार फ्रेम बदलून GIF सारखे लूप चालवणे
    LaunchedEffect(playing, currentStep, selectedSpeed) {
        if (playing) {
            delay(selectedSpeed.delayMs)
            currentStep = (currentStep + 1) % 12
        }
    }

    if (!showChrome) {
        Box(
            modifier = modifier.background(c.bg),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(animationSpec = tween(450)) togetherWith fadeOut(animationSpec = tween(450))
                },
                label = "surya_sprite_frame_embedded"
            ) { stepIndex ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawSuryaSpriteFrame(spriteSheet, stepIndex, if (playing) breathZoom else 1f)
                }
            }
        }
        return
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = c.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // वरचा हेडर आणि पायरी क्रमांक
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "सूर्यनमस्कार GIF प्लेयर",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.peach.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "पायरी ${currentStep + 1} / १२",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.peach,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // इमेजमधील ४x३ ग्रिडमधून सध्याची पायरी क्रॉप करून मोठी दाखवणारा बॉक्स
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.bg),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(450)) togetherWith fadeOut(animationSpec = tween(450))
                    },
                    label = "surya_sprite_frame_card"
                ) { stepIndex ->
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawSuryaSpriteFrame(spriteSheet, stepIndex, if (playing) breathZoom else 1f)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // सक्रिय पायरीचे नाव आणि श्वास सूचना
            Text(
                text = SuryaStepNames[currentStep],
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = c.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // वेग निवड पिल्स
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                AnimationSpeed.entries.forEach { speed ->
                    val isSelected = selectedSpeed == speed
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSpeed = speed },
                        label = {
                            Text(
                                text = speed.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.primary,
                            selectedLabelColor = Color.White,
                            containerColor = c.cardElevated,
                            labelColor = c.inkPrimary
                        ),
                        border = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Play / Pause आणि Next / Previous बटणे
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                IconButton(
                    onClick = {
                        currentStep = if (currentStep == 0) 11 else currentStep - 1
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(c.cardElevated, CircleShape)
                ) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "मागील", tint = c.primary)
                }

                Button(
                    onClick = { internalPlaying = !internalPlaying },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = c.peach),
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "सुरू/थांबवा",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(
                    onClick = {
                        currentStep = (currentStep + 1) % 12
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(c.cardElevated, CircleShape)
                ) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "पुढील", tint = c.primary)
                }
            }
        }
    }
}

/**
 * Crops the active 4x3 grid cell out of the Surya Namaskar sprite sheet and
 * draws it centered (aspect-preserved) into the current canvas.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSuryaSpriteFrame(
    spriteSheet: ImageBitmap,
    stepIndex: Int,
    zoom: Float = 1f
) {
    val cols = 4
    val rows = 3
    val col = stepIndex % cols
    val row = stepIndex / cols

    // स्प्राइट शीटची खरी रचना: वर ~२०% टायटल हेडर, त्याखाली ४x३ कार्ड्स.
    // प्रत्येक कार्ड 314px अंतरावर सुरू होते आणि ~267x165 px आकाराचे आहे.
    val left = (spriteSheet.width * (0.0491f + col * 0.2336f)).toInt()
    val top = (spriteSheet.height * (0.2037f + row * 0.2659f)).toInt()
    val srcW = (spriteSheet.width * 0.1987f).toInt()
    val srcH = (spriteSheet.height * 0.2183f).toInt()

    val srcOffset = IntOffset(x = left, y = top)
    val srcSize = IntSize(width = srcW, height = srcH)

    // Preserve the cell's aspect ratio, center it, and apply a gentle breathing zoom.
    val baseScale = minOf(size.width / srcW.toFloat(), size.height / srcH.toFloat())
    val scale = baseScale * zoom
    val dstW = srcW * scale
    val dstH = srcH * scale
    val dstOffset = IntOffset(
        x = ((size.width - dstW) / 2f).toInt(),
        y = ((size.height - dstH) / 2f).toInt()
    )

    drawImage(
        image = spriteSheet,
        srcOffset = srcOffset,
        srcSize = srcSize,
        dstOffset = dstOffset,
        dstSize = IntSize(dstW.toInt(), dstH.toInt())
    )
}
