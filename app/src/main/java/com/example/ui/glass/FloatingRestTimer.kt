package com.example.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MetricLargeStyle
import com.example.util.DateUtils
import com.example.util.RestTimerState

@Composable
fun FloatingRestTimerOverlay(
    state: RestTimerState,
    onStartPreset: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onReset: () -> Unit,
    onAdjust: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val presets = listOf(30, 60, 90, 120, 180)
    val progress = if (state.totalSec > 0) state.remainingSec.toFloat() / state.totalSec.toFloat() else 0f

    AnimatedVisibility(
        visible = state.visible,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(14.dp),
            accentTint = if (state.finishedBanner) EmeraldGlow else ElectricBlue
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (state.finishedBanner) "REST COMPLETE" else "REST TIMER",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.finishedBanner) EmeraldGlow else CyanGlow
                        )
                        Text(
                            text = DateUtils.formatDuration(state.remainingSec.toLong()),
                            style = MetricLargeStyle.copy(fontSize = 28.sp),
                            color = tokens.textPrimary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onAdjust(-15) },
                            modifier = Modifier.testTag("rest_minus_15")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Subtract 15 seconds", tint = tokens.textSecondary)
                        }
                        IconButton(
                            onClick = onTogglePause,
                            modifier = Modifier
                                .testTag("rest_play_pause")
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ElectricBlue, EmeraldGlow)))
                        ) {
                            Icon(
                                imageVector = if (state.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (state.running) "Pause timer" else "Start timer",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { onAdjust(15) },
                            modifier = Modifier.testTag("rest_plus_15")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add 15 seconds", tint = tokens.textSecondary)
                        }
                        IconButton(onClick = onReset, modifier = Modifier.testTag("rest_reset")) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset timer", tint = tokens.textSecondary)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("rest_dismiss")) {
                            Icon(Icons.Filled.Close, contentDescription = "Close rest timer", tint = tokens.textSecondary)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                // Liquid progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(ElectricBlue, CyanGlow, EmeraldGlow)))
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { sec ->
                        val active = state.totalSec == sec
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) tokens.accentBlue.copy(alpha = 0.35f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .clickable { onStartPreset(sec) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${sec}s",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (active) Color.White else tokens.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
