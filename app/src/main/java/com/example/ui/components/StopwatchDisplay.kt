package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.OrangeContainer
import com.example.ui.theme.OrangeOnContainer
import com.example.ui.theme.OrangePreparation
import com.example.ui.theme.SleekBlueContainer
import com.example.ui.theme.SleekBlueOnContainer
import com.example.ui.theme.SleekBluePrimary
import com.example.util.TimeFormatter
import com.example.viewmodel.TimerState

@Composable
fun StopwatchDisplay(
    elapsedTimeMillis: Long,
    timerState: TimerState,
    selectedDelaySeconds: Int,
    lapCount: Int,
    modifier: Modifier = Modifier
) {
    val stateColor by animateColorAsState(
        when (timerState) {
            TimerState.IDLE -> SleekBluePrimary
            TimerState.COUNTDOWN -> OrangePreparation
            TimerState.RUNNING -> EmeraldSuccess
            TimerState.PAUSED -> CrimsonStop
        },
        label = "stateColor"
    )

    val stateText = when (timerState) {
        TimerState.IDLE -> "WAITING TO START"
        TimerState.COUNTDOWN -> "PREPARATION COUNTDOWN"
        TimerState.RUNNING -> "SWIM TIMER RUNNING"
        TimerState.PAUSED -> "SESSION PAUSED"
    }

    val formattedTime = TimeFormatter.formatMillis(elapsedTimeMillis)
    val parts = formattedTime.split(".")
    val mainTime = parts.getOrNull(0) ?: "00:00"
    val milliTime = parts.getOrNull(1) ?: "00"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stopwatch_display"),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode Indicator (Pill badge)
            Surface(
                shape = CircleShape,
                color = when (timerState) {
                    TimerState.IDLE -> SleekBlueContainer
                    TimerState.COUNTDOWN -> OrangeContainer
                    TimerState.RUNNING -> EmeraldSuccess.copy(alpha = 0.15f)
                    TimerState.PAUSED -> CrimsonStop.copy(alpha = 0.15f)
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(stateColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stateText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black,
                        color = when (timerState) {
                            TimerState.IDLE -> SleekBlueOnContainer
                            TimerState.COUNTDOWN -> OrangeOnContainer
                            TimerState.RUNNING -> EmeraldSuccess
                            TimerState.PAUSED -> CrimsonStop
                        },
                        letterSpacing = 1.2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Large Timer
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = mainTime,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = (-2).sp
                )
                Text(
                    text = ".$milliTime",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Text(
                text = "Elapsed Session Time",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Extra Info Badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Delay Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OrangeContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangePreparation.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = OrangePreparation,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Delay: ${selectedDelaySeconds}s",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OrangeOnContainer
                        )
                    }
                }

                // Laps Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SleekBlueContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekBluePrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = SleekBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Laps: $lapCount",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekBlueOnContainer
                        )
                    }
                }
            }
        }
    }
}

