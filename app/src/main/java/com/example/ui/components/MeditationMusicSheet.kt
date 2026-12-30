package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.MeditationMusicTrack
import com.example.data.UiStrings
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors
import kotlin.math.roundToInt

/**
 * Sunrise-themed modal bottom sheet supporting both Dark and Light modes for picking
 * from 3 soothing offline background meditation tracks with Om Resonance as default.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeditationMusicSheet(
    musicEnabled: Boolean,
    selectedTrack: MeditationMusicTrack,
    volume: Float,
    language: AppLanguage,
    strings: UiStrings,
    onToggleMusic: (Boolean) -> Unit,
    onSelectTrack: (MeditationMusicTrack) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val c = yogColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val titleText = when (language) {
        AppLanguage.MARATHI -> "ध्यान पार्श्वसंगीत"
        AppLanguage.HINDI -> "ध्यान पृष्ठभूमि संगीत"
        AppLanguage.ENGLISH -> "Meditation Music"
    }
    val subtitleText = when (language) {
        AppLanguage.MARATHI -> "१००% ऑफलाईन • आवाज बोलताना संगीत आपोआप मऊ होते"
        AppLanguage.HINDI -> "१००% ऑफ़लाइन • आवाज़ के दौरान संगीत अपने-आप धीमा होता है"
        AppLanguage.ENGLISH -> "100% offline • Auto-ducks softly during voice guidance"
    }
    val volumeLabel = when (language) {
        AppLanguage.MARATHI -> "संगीताचा आवाज"
        AppLanguage.HINDI -> "संगीत की आवाज़"
        AppLanguage.ENGLISH -> "Music Volume"
    }
    val doneLabel = when (language) {
        AppLanguage.MARATHI -> "पूर्ण"
        AppLanguage.HINDI -> "पूर्ण"
        AppLanguage.ENGLISH -> "Done"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface,
        contentColor = c.inkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(c.primary, c.rose))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = c.inkSecondary
                            )
                        )
                    }
                }
                Switch(
                    checked = musicEnabled,
                    onCheckedChange = onToggleMusic,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = c.onPrimary,
                        checkedTrackColor = c.primary,
                        uncheckedThumbColor = c.inkSecondary,
                        uncheckedTrackColor = c.cardElevated
                    ),
                    modifier = Modifier.testTag("music_sheet_switch")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MeditationMusicTrack.entries.forEach { track ->
                    val isSelected = musicEnabled && selectedTrack == track
                    val (icon, accentColor) = when (track) {
                        MeditationMusicTrack.OM_DRONE -> Icons.Rounded.SelfImprovement to c.gold
                        MeditationMusicTrack.GENTLE_RAIN -> Icons.Rounded.WaterDrop to c.lavender
                        MeditationMusicTrack.SINGING_BOWLS -> Icons.Rounded.Spa to c.rose
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) c.cardElevated else c.card,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accentColor else c.glassStroke
                        ),
                        shadowElevation = if (!c.isDark && isSelected) 4.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectTrack(track) }
                            .testTag("music_track_${track.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = if (isSelected) 0.24f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title(language),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = c.inkPrimary
                                    )
                                )
                                Text(
                                    text = track.subtitle(language),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = c.inkSecondary
                                    )
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = c.inkPrimary.copy(alpha = 0.16f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = c.cardElevated,
                border = BorderStroke(1.dp, c.glassStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = c.peach,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = volumeLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = c.inkAccentSoft,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Text(
                            text = "${strings.formatDigits((volume * 100).roundToInt(), language)}%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = c.gold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }
                    Slider(
                        value = volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0.15f..1.0f,
                        enabled = musicEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = c.primary,
                            activeTrackColor = c.peach,
                            inactiveTrackColor = c.inkPrimary.copy(alpha = 0.16f),
                            disabledThumbColor = c.inkSecondary.copy(alpha = 0.5f),
                            disabledActiveTrackColor = c.inkSecondary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_volume_slider")
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.primary,
                    contentColor = c.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("music_sheet_done_button")
            ) {
                Text(
                    text = doneLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
