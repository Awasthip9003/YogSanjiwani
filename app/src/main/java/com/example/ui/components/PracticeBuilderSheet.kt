package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.InstructionLevel
import com.example.data.PracticeBuilderConfig
import com.example.data.PracticeSequenceGenerator
import com.example.data.UiStrings
import com.example.data.YogaBoostFocus
import com.example.data.YogaLevel
import com.example.data.YogaPace
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageGlow
import com.example.ui.theme.TulsiGreen
import com.example.ui.theme.yogColors

/**
 * Compact Down Dog-style Practice Customizer card displayed on the Home screen.
 * Shows current Duration / Focus / Level / Voice pills and launches the full Builder sheet.
 */
@Composable
fun DownDogBuilderHomeCard(
    config: PracticeBuilderConfig,
    language: AppLanguage,
    strings: UiStrings,
    onOpenBuilder: () -> Unit,
    onStartCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = when (language) {
        AppLanguage.MARATHI -> "तुमचा स्वतःचा सराव बनवा"
        AppLanguage.HINDI -> "अपना अभ्यास खुद बनाएं"
        AppLanguage.ENGLISH -> "Customize Your Practice"
    }
    val customizeBtn = when (language) {
        AppLanguage.MARATHI -> "बदला"
        AppLanguage.HINDI -> "बदलें"
        AppLanguage.ENGLISH -> "Customize"
    }
    val startBtn = when (language) {
        AppLanguage.MARATHI -> "सुरू करा"
        AppLanguage.HINDI -> "शुरू करें"
        AppLanguage.ENGLISH -> "Start"
    }

    val c = yogColors
    Surface(
        onClick = onOpenBuilder,
        shape = RoundedCornerShape(24.dp),
        color = c.card,
        border = BorderStroke(1.dp, c.primary.copy(alpha = if (c.isDark) 0.45f else 0.35f)),
        shadowElevation = if (c.isDark) 0.dp else 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("downdog_home_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            c.primary.copy(alpha = if (c.isDark) 0.22f else 0.12f),
                            c.card
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = c.primary.copy(alpha = 0.18f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = title,
                                tint = c.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = c.inkPrimary
                        )
                        Text(
                            text = "${strings.formatDigits(config.durationMinutes, language)} ${strings.minutesWord} • ${config.boost.label.get(language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = c.peach,
                    modifier = Modifier.size(20.dp)
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    SummaryChip("${strings.formatDigits(config.durationMinutes, language)} ${strings.minutesWord}")
                }
                item { SummaryChip(config.level.label.get(language)) }
                item { SummaryChip(config.pace.label.get(language)) }
                item { SummaryChip(config.instructionLevel.label.get(language)) }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onOpenBuilder,
                    shape = RoundedCornerShape(50),
                    color = c.cardElevated,
                    border = BorderStroke(1.dp, c.glassStroke),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("downdog_customize_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = c.inkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = customizeBtn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = c.inkPrimary
                        )
                    }
                }
                Surface(
                    onClick = onStartCustom,
                    shape = RoundedCornerShape(50),
                    color = if (c.isDark) PureWhite else c.primary,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("downdog_start_button")
                ) {
                    val ctaInk = if (c.isDark) ObsidianDeep else PureWhite
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = ctaInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = startBtn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ctaInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryChip(text: String) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(50),
        color = c.cardElevated,
        border = BorderStroke(1.dp, c.glassStroke)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = c.inkAccentSoft,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

/**
 * Full interactive Down Dog-style Practice Builder ModalBottomSheet.
 * Lets users customize Duration, Focus Boost, Level, Pace, Voice Guidance Density,
 * preview the live generated pose sequence, and restore excluded poses.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeBuilderSheet(
    config: PracticeBuilderConfig,
    language: AppLanguage,
    strings: UiStrings,
    onConfigChange: (PracticeBuilderConfig) -> Unit,
    onStartPractice: (PracticeBuilderConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val c = yogColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val previewRoutine = remember(config, language) {
        PracticeSequenceGenerator.buildCustomRoutine(config, language)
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "तुमचा योग सराव बनवा"
                            AppLanguage.HINDI -> "अपना योग अभ्यास बनाएं"
                            AppLanguage.ENGLISH -> "Practice Builder"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    Text(
                        text = "${strings.formatDigits(config.durationMinutes, language)} ${strings.minutesWord} • ${strings.formatDigits(previewRoutine.steps.size, language)} ${when (language) {
                            AppLanguage.MARATHI -> "आसने"
                            AppLanguage.HINDI -> "आसन"
                            AppLanguage.ENGLISH -> "poses"
                        }} • ${config.pace.label.get(language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = c.inkSecondary
                    )
                }
            }

            // 1. Duration selector
            BuilderSection(
                label = when (language) {
                    AppLanguage.MARATHI -> "वेळ निवडा (Duration)"
                    AppLanguage.HINDI -> "समय चुनें (Duration)"
                    AppLanguage.ENGLISH -> "Duration"
                }
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PracticeBuilderConfig.durationOptions) { mins ->
                        BuilderOptionPill(
                            label = "${strings.formatDigits(mins, language)} ${strings.minutesWord}",
                            selected = config.durationMinutes == mins,
                            onClick = { onConfigChange(config.copy(durationMinutes = mins)) },
                            testTag = "builder_duration_$mins"
                        )
                    }
                }
            }

            // 2. Focus Boost selector
            BuilderSection(
                label = when (language) {
                    AppLanguage.MARATHI -> "विशेष भर (Focus Boost)"
                    AppLanguage.HINDI -> "विशेष फोकस (Boost)"
                    AppLanguage.ENGLISH -> "Focus Boost"
                }
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(YogaBoostFocus.entries) { boost ->
                        BuilderOptionPill(
                            label = boost.label.get(language),
                            selected = config.boost == boost,
                            onClick = { onConfigChange(config.copy(boost = boost)) },
                            testTag = "builder_boost_${boost.name.lowercase()}"
                        )
                    }
                }
            }

            // 3. Level selector
            BuilderSection(
                label = when (language) {
                    AppLanguage.MARATHI -> "स्तर (Level)"
                    AppLanguage.HINDI -> "स्तर (Level)"
                    AppLanguage.ENGLISH -> "Level"
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YogaLevel.entries.forEach { lvl ->
                        BuilderOptionPill(
                            label = lvl.label.get(language),
                            selected = config.level == lvl,
                            onClick = { onConfigChange(config.copy(level = lvl)) },
                            modifier = Modifier.weight(1f),
                            testTag = "builder_level_${lvl.name.lowercase()}"
                        )
                    }
                }
            }

            // 4. Pace selector
            BuilderSection(
                label = when (language) {
                    AppLanguage.MARATHI -> "गती (Pace)"
                    AppLanguage.HINDI -> "गति (Pace)"
                    AppLanguage.ENGLISH -> "Pace"
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YogaPace.entries.forEach { pace ->
                        BuilderOptionPill(
                            label = pace.label.get(language),
                            selected = config.pace == pace,
                            onClick = { onConfigChange(config.copy(pace = pace)) },
                            modifier = Modifier.weight(1f),
                            testTag = "builder_pace_${pace.name.lowercase()}"
                        )
                    }
                }
            }

            // 5. Voice Instructions Density
            BuilderSection(
                label = when (language) {
                    AppLanguage.MARATHI -> "आवाज मार्गदर्शन (Instructions)"
                    AppLanguage.HINDI -> "आवाज़ मार्गदर्शन (Instructions)"
                    AppLanguage.ENGLISH -> "Voice Instructions"
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InstructionLevel.entries.forEach { inst ->
                        BuilderOptionPill(
                            label = inst.label.get(language),
                            selected = config.instructionLevel == inst,
                            onClick = { onConfigChange(config.copy(instructionLevel = inst)) },
                            modifier = Modifier.weight(1f),
                            testTag = "builder_voice_${inst.name.lowercase()}"
                        )
                    }
                }
            }

            // 6. Live Sequence Preview + Restore Excluded Poses
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "तयार झालेली आसनांची यादी"
                            AppLanguage.HINDI -> "तैयार आसन क्रम"
                            AppLanguage.ENGLISH -> "Generated Sequence"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.inkAccentSoft
                    )
                    if (config.excludedStepIds.isNotEmpty()) {
                        Surface(
                            onClick = { onConfigChange(config.copy(excludedStepIds = emptySet())) },
                            shape = RoundedCornerShape(50),
                            color = c.peach.copy(alpha = 0.20f),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = c.peach,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.MARATHI -> "वगळलेले परत आणा"
                                        AppLanguage.HINDI -> "सभी वापस लाएं"
                                        AppLanguage.ENGLISH -> "Restore (${config.excludedStepIds.size})"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.peach
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(previewRoutine.steps) { pose ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = c.cardElevated,
                            border = BorderStroke(1.dp, c.glassStroke)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "${strings.formatDigits(pose.stepNumber, language)}. ${pose.displayTitle(language)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.formatDuration(pose.durationSeconds, language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                onClick = { onStartPractice(config) },
                shape = RoundedCornerShape(50),
                color = if (c.isDark) PureWhite else c.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("builder_start_practice_button")
            ) {
                val ctaInk = if (c.isDark) ObsidianDeep else PureWhite
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ctaInk,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "सराव सुरू करा (${strings.formatDigits(config.durationMinutes, language)} मि.)"
                            AppLanguage.HINDI -> "अभ्यास शुरू करें (${strings.formatDigits(config.durationMinutes, language)} मि.)"
                            AppLanguage.ENGLISH -> "Start Practice (${config.durationMinutes} Min)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ctaInk
                    )
                }
            }
        }
    }
}

@Composable
private fun BuilderSection(
    label: String,
    content: @Composable () -> Unit
) {
    val c = yogColors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = c.inkAccentSoft
        )
        content()
    }
}

@Composable
private fun BuilderOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val c = yogColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) (if (c.isDark) SageGlow else c.primary) else c.cardElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) (if (c.isDark) TulsiGreen else c.primary) else c.glassStroke
        ),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) PureWhite else c.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
