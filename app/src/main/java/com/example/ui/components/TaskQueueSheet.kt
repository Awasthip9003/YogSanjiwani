package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AutoQueuePresets
import com.example.data.UiStrings
import com.example.data.YogaRoutinesRepository
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors

/**
 * Interactive ModalBottomSheet letting users build, reorder, loop, and launch
 * a continuous sequential yoga task queue ("एक के बाद एक चलने वाले टास्क").
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskQueueSheet(
    queueIds: List<String>,
    loopEnabled: Boolean,
    restSeconds: Int,
    language: AppLanguage,
    strings: UiStrings,
    onAddRoutine: (String) -> Unit,
    onRemoveIndex: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onApplyPreset: (List<String>) -> Unit,
    onToggleLoop: (Boolean) -> Unit,
    onSelectRestSeconds: (Int) -> Unit,
    onStartQueue: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = yogColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val resolvedRoutines = queueIds.map { YogaRoutinesRepository.findRoutineById(it) }
    val totalMinutes = (resolvedRoutines.sumOf { it.totalDurationSeconds } / 60).coerceAtLeast(1)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface,
        contentColor = c.inkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = c.primary.copy(alpha = 0.18f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                            contentDescription = null,
                            tint = c.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "सलग टास्क क्रम (एकापाठोपाठ एक)"
                            AppLanguage.HINDI -> "लगातार टास्क श्रृंखला (एक के बाद एक)"
                            AppLanguage.ENGLISH -> "Sequential Task Queue"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    Text(
                        text = "${strings.formatDigits(resolvedRoutines.size, language)} " +
                            when (language) {
                                AppLanguage.MARATHI -> "टास्क • एकूण ${strings.formatDigits(totalMinutes, language)} मिनिटे"
                                AppLanguage.HINDI -> "टास्क • कुल ${strings.formatDigits(totalMinutes, language)} मिनट"
                                AppLanguage.ENGLISH -> "tasks • $totalMinutes min total"
                            },
                        style = MaterialTheme.typography.labelMedium,
                        color = c.peach
                    )
                }
            }

            // One-Tap Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when (language) {
                        AppLanguage.MARATHI -> "तयार क्रम (१ टॅपमध्ये निवडा)"
                        AppLanguage.HINDI -> "तैयार श्रृंखला (१ टैप में चुनें)"
                        AppLanguage.ENGLISH -> "Quick Presets"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.inkAccentSoft
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AutoQueuePresets.all.forEach { preset ->
                        val isMatch = queueIds == preset.routineIds
                        Surface(
                            onClick = { onApplyPreset(preset.routineIds) },
                            shape = RoundedCornerShape(50),
                            color = if (isMatch) c.primary else c.card,
                            border = BorderStroke(1.dp, if (isMatch) c.primary else c.glassStroke),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("queue_preset_${preset.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = preset.title(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isMatch) PureWhite else c.inkPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Loop Toggle + Rest Gap Between Tasks
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.glassStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Loop, contentDescription = null, tint = c.lavender)
                            Column {
                                Text(
                                    text = when (language) {
                                        AppLanguage.MARATHI -> "पुन्हा सुरू ठेवा (Auto-Loop)"
                                        AppLanguage.HINDI -> "लगातार दोहराएं (Auto-Loop)"
                                        AppLanguage.ENGLISH -> "Continuous Loop"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.MARATHI -> "शेवटचा टास्क झाल्यावर पुन्हा १ पासून सुरू"
                                        AppLanguage.HINDI -> "अंतिम टास्क के बाद फिर से १ से शुरू"
                                        AppLanguage.ENGLISH -> "Restarts from task 1 when finished"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                            }
                        }
                        Switch(
                            checked = loopEnabled,
                            onCheckedChange = onToggleLoop,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = c.lavender
                            ),
                            modifier = Modifier.testTag("queue_loop_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.MARATHI -> "विश्रांती:"
                                AppLanguage.HINDI -> "विश्राम:"
                                AppLanguage.ENGLISH -> "Gap:"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = c.inkSecondary
                        )
                        listOf(0, 10, 20, 30).forEach { sec ->
                            val selected = restSeconds == sec
                            Surface(
                                onClick = { onSelectRestSeconds(sec) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) c.peach else c.cardElevated,
                                border = BorderStroke(1.dp, if (selected) c.peach else c.glassStroke),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("queue_gap_$sec")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (sec == 0) {
                                            when (language) {
                                                AppLanguage.MARATHI -> "थेट"
                                                AppLanguage.HINDI -> "सीधा"
                                                AppLanguage.ENGLISH -> "0s"
                                            }
                                        } else {
                                            "${strings.formatDigits(sec, language)}s"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) ObsidianDeep else c.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ordered Active Queue Items
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when (language) {
                        AppLanguage.MARATHI -> "चालण्याचा क्रम (${strings.formatDigits(resolvedRoutines.size, language)})"
                        AppLanguage.HINDI -> "चलने का क्रम (${strings.formatDigits(resolvedRoutines.size, language)})"
                        AppLanguage.ENGLISH -> "Queue Order (${resolvedRoutines.size})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary
                )

                resolvedRoutines.forEachIndexed { idx, routine ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = c.card,
                        border = BorderStroke(1.dp, c.glassStroke),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("queue_item_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = c.primary,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = strings.formatDigits(idx + 1, language),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = routine.displayTitle(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.formatMinutes(routine.totalDurationSeconds, language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                            }
                            IconButton(
                                onClick = { onMoveUp(idx) },
                                enabled = idx > 0,
                                modifier = Modifier.testTag("queue_up_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Move up",
                                    tint = if (idx > 0) c.inkPrimary else c.inkSecondary.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = { onMoveDown(idx) },
                                enabled = idx < resolvedRoutines.lastIndex,
                                modifier = Modifier.testTag("queue_down_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Move down",
                                    tint = if (idx < resolvedRoutines.lastIndex) c.inkPrimary else c.inkSecondary.copy(alpha = 0.35f)
                                )
                            }
                            IconButton(
                                onClick = { onRemoveIndex(idx) },
                                enabled = resolvedRoutines.size > 1,
                                modifier = Modifier.testTag("queue_remove_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove task",
                                    tint = if (resolvedRoutines.size > 1) c.rose else c.inkSecondary.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }

            // Add More Tasks to Queue
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when (language) {
                        AppLanguage.MARATHI -> "+ क्रममध्ये टास्क जोडा"
                        AppLanguage.HINDI -> "+ श्रृंखला में टास्क जोड़ें"
                        AppLanguage.ENGLISH -> "+ Add Task to Queue"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.inkAccentSoft
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YogaRoutinesRepository.allRoutines.forEach { routine ->
                        Surface(
                            onClick = { onAddRoutine(routine.id) },
                            shape = RoundedCornerShape(50),
                            color = c.cardElevated,
                            border = BorderStroke(1.dp, c.glassStroke),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("queue_add_${routine.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = c.peach, modifier = Modifier.size(18.dp))
                                Text(
                                    text = routine.displayShortTitle(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = c.inkPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Primary Launch Button
            Button(
                onClick = onStartQueue,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (c.isDark) PureWhite else c.primary,
                    contentColor = if (c.isDark) ObsidianDeep else PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("queue_start_btn")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        AppLanguage.MARATHI -> "सलग सुरू करा (${strings.formatDigits(resolvedRoutines.size, language)} टास्क)"
                        AppLanguage.HINDI -> "लगातार शुरू करें (${strings.formatDigits(resolvedRoutines.size, language)} टास्क)"
                        AppLanguage.ENGLISH -> "Start Continuous Flow (${resolvedRoutines.size})"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
