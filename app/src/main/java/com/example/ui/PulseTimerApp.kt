package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ChronometerDial
import kotlin.math.roundToInt

@Composable
fun PulseTimerApp(
    uiState: PulseTimerUiState,
    onSelectDestination: (PulseDestination) -> Unit,
    onToggleTheme: () -> Unit,
    onSelectPreset: (TimerPreset, Boolean) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onAdjustMinutes: (Int) -> Unit,
    onUpdateCustomMinutes: (Int) -> Unit,
    onApplyCustomDuration: () -> Unit
) {
    if (uiState.activeDestination != PulseDestination.TIMER) {
        BackHandler {
            onSelectDestination(PulseDestination.TIMER)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        if (useNavigationRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = uiState.activeDestination == PulseDestination.TIMER,
                        onClick = { onSelectDestination(PulseDestination.TIMER) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeDestination == PulseDestination.TIMER) {
                                    Icons.Filled.Timer
                                } else {
                                    Icons.Outlined.Timer
                                },
                                contentDescription = stringResource(R.string.tab_timer)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_timer)) },
                        modifier = Modifier.testTag("nav_timer_rail")
                    )
                    NavigationRailItem(
                        selected = uiState.activeDestination == PulseDestination.ROUTINES,
                        onClick = { onSelectDestination(PulseDestination.ROUTINES) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeDestination == PulseDestination.ROUTINES) {
                                    Icons.Filled.Tune
                                } else {
                                    Icons.Outlined.Tune
                                },
                                contentDescription = stringResource(R.string.tab_presets)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_presets)) },
                        modifier = Modifier.testTag("nav_routines_rail")
                    )
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    PulseContentHost(
                        uiState = uiState,
                        contentPadding = innerPadding,
                        onToggleTheme = onToggleTheme,
                        onSelectPreset = onSelectPreset,
                        onToggleStartPause = onToggleStartPause,
                        onReset = onReset,
                        onAdjustMinutes = onAdjustMinutes,
                        onUpdateCustomMinutes = onUpdateCustomMinutes,
                        onApplyCustomDuration = onApplyCustomDuration
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = uiState.activeDestination == PulseDestination.TIMER,
                            onClick = { onSelectDestination(PulseDestination.TIMER) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.activeDestination == PulseDestination.TIMER) {
                                        Icons.Filled.Timer
                                    } else {
                                        Icons.Outlined.Timer
                                    },
                                    contentDescription = stringResource(R.string.tab_timer)
                                )
                            },
                            label = { Text(stringResource(R.string.tab_timer)) },
                            modifier = Modifier.testTag("nav_timer_tab")
                        )
                        NavigationBarItem(
                            selected = uiState.activeDestination == PulseDestination.ROUTINES,
                            onClick = { onSelectDestination(PulseDestination.ROUTINES) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.activeDestination == PulseDestination.ROUTINES) {
                                        Icons.Filled.Tune
                                    } else {
                                        Icons.Outlined.Tune
                                    },
                                    contentDescription = stringResource(R.string.tab_presets)
                                )
                            },
                            label = { Text(stringResource(R.string.tab_presets)) },
                            modifier = Modifier.testTag("nav_routines_tab")
                        )
                    }
                }
            ) { innerPadding ->
                PulseContentHost(
                    uiState = uiState,
                    contentPadding = innerPadding,
                    onToggleTheme = onToggleTheme,
                    onSelectPreset = onSelectPreset,
                    onToggleStartPause = onToggleStartPause,
                    onReset = onReset,
                    onAdjustMinutes = onAdjustMinutes,
                    onUpdateCustomMinutes = onUpdateCustomMinutes,
                    onApplyCustomDuration = onApplyCustomDuration
                )
            }
        }
    }
}

@Composable
private fun PulseContentHost(
    uiState: PulseTimerUiState,
    contentPadding: PaddingValues,
    onToggleTheme: () -> Unit,
    onSelectPreset: (TimerPreset, Boolean) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onAdjustMinutes: (Int) -> Unit,
    onUpdateCustomMinutes: (Int) -> Unit,
    onApplyCustomDuration: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        // Subtle atmospheric hero art pinned to top edge with seamless gradient scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_focus_ambient_1796869067030),
                contentDescription = stringResource(R.string.cd_ambient_backdrop),
                contentScale = ContentScale.Crop,
                alpha = if (uiState.darkTheme) 0.42f else 0.16f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            TopHeaderBar(
                darkTheme = uiState.darkTheme,
                onToggleTheme = onToggleTheme,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )

            AnimatedContent(
                targetState = uiState.activeDestination,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                },
                label = "destination_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) { destination ->
                when (destination) {
                    PulseDestination.TIMER -> TimerMainScreen(
                        uiState = uiState,
                        onSelectPreset = { preset -> onSelectPreset(preset, false) },
                        onToggleStartPause = onToggleStartPause,
                        onReset = onReset,
                        onAdjustMinutes = onAdjustMinutes
                    )
                    PulseDestination.ROUTINES -> RoutinesScreen(
                        uiState = uiState,
                        onSelectPreset = { preset -> onSelectPreset(preset, true) },
                        onUpdateCustomMinutes = onUpdateCustomMinutes,
                        onApplyCustomDuration = onApplyCustomDuration
                    )
                }
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
    ) {
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.header_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                .testTag("toggle_theme_button")
        ) {
            Icon(
                imageVector = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = stringResource(R.string.cd_toggle_theme),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TimerMainScreen(
    uiState: PulseTimerUiState,
    onSelectPreset: (TimerPreset) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onAdjustMinutes: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DefaultTimerPresets, key = { it.id }) { preset ->
                    val isSelected = uiState.selectedPreset.id == preset.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPreset(preset)
                            }
                            .testTag("preset_chip_${preset.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = presetIcon(preset.id),
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(preset.titleRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            ChronometerDial(
                formattedTime = uiState.formattedTime,
                progress = uiState.progress,
                status = uiState.status,
                presetLabel = stringResource(uiState.selectedPreset.titleRes),
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjustMinutes(-1)
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("subtract_minute_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_subtract_minute),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleStartPause()
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1.8f)
                        .height(58.dp)
                        .testTag("primary_timer_button")
                ) {
                    Icon(
                        imageVector = if (uiState.status == TimerStatus.RUNNING) {
                            Icons.Filled.Pause
                        } else {
                            Icons.Filled.PlayArrow
                        },
                        contentDescription = stringResource(R.string.cd_toggle_timer),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (uiState.status) {
                            TimerStatus.RUNNING -> stringResource(R.string.action_pause)
                            TimerStatus.PAUSED -> stringResource(R.string.action_resume)
                            TimerStatus.READY, TimerStatus.COMPLETED -> stringResource(R.string.action_start)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReset()
                    },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("reset_timer_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_timer)
                    )
                }

                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjustMinutes(1)
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("add_minute_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_add_minute),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricTile(
                    label = stringResource(R.string.session_counter_label),
                    value = uiState.completedSessions.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = stringResource(R.string.focus_minutes_label),
                    value = "${uiState.totalFocusedMinutes}m",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RoutinesScreen(
    uiState: PulseTimerUiState,
    onSelectPreset: (TimerPreset) -> Unit,
    onUpdateCustomMinutes: (Int) -> Unit,
    onApplyCustomDuration: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.custom_duration_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                R.string.custom_duration_minutes_format,
                                uiState.customDurationMinutes
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = uiState.customDurationMinutes.toFloat(),
                        onValueChange = { onUpdateCustomMinutes(it.roundToInt()) },
                        valueRange = 1f..90f,
                        modifier = Modifier.testTag("custom_duration_slider")
                    )

                    Button(
                        onClick = onApplyCustomDuration,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("apply_custom_duration_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_start),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        items(DefaultTimerPresets, key = { it.id }) { preset ->
            val isSelected = uiState.selectedPreset.id == preset.id
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onSelectPreset(preset) }
                    .testTag("routine_card_${preset.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = presetIcon(preset.id),
                            contentDescription = stringResource(R.string.cd_select_preset),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(preset.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(preset.descriptionRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.custom_duration_minutes_format,
                            preset.durationSeconds / 60
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private fun presetIcon(id: String): ImageVector = when (id) {
    "sprint" -> Icons.Outlined.Bolt
    "focus" -> Icons.Outlined.LocalFireDepartment
    "marathon" -> Icons.Outlined.SelfImprovement
    else -> Icons.Outlined.Coffee
}
