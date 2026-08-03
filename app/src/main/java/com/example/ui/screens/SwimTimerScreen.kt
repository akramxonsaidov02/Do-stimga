package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CountdownOverlay
import com.example.ui.components.DelaySelector
import com.example.ui.components.LapList
import com.example.ui.components.SaveSessionDialog
import com.example.ui.components.StopwatchDisplay
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.OrangePreparation
import com.example.ui.theme.SleekBlueContainer
import com.example.ui.theme.SleekBlueOnContainer
import com.example.ui.theme.SleekBluePrimary
import com.example.viewmodel.SwimTimerViewModel
import com.example.viewmodel.TimerState

@Composable
fun SwimTimerScreen(
    viewModel: SwimTimerViewModel,
    modifier: Modifier = Modifier
) {
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val selectedDelaySeconds by viewModel.selectedDelaySeconds.collectAsStateWithLifecycle()
    val countdownRemainingSeconds by viewModel.countdownRemainingSeconds.collectAsStateWithLifecycle()
    val elapsedTimeMillis by viewModel.elapsedTimeMillis.collectAsStateWithLifecycle()
    val laps by viewModel.laps.collectAsStateWithLifecycle()

    val selectedPoolLength by viewModel.selectedPoolLengthMeters.collectAsStateWithLifecycle()
    val selectedStroke by viewModel.selectedStrokeType.collectAsStateWithLifecycle()

    var showSaveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header Bar (Sleek Interface Style)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SleekBluePrimary,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pool,
                            contentDescription = "SwimTimer Icon",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SWIMTIMER",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = SleekBlueContainer
                ) {
                    Text(
                        text = "${selectedPoolLength}m ${selectedStroke}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SleekBlueOnContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Delay Selector Card
        DelaySelector(
            selectedDelaySeconds = selectedDelaySeconds,
            enabled = timerState == TimerState.IDLE,
            onDelaySelected = { viewModel.setDelaySeconds(it) }
        )

        // Main Hero Stopwatch Display
        StopwatchDisplay(
            elapsedTimeMillis = elapsedTimeMillis,
            timerState = timerState,
            selectedDelaySeconds = selectedDelaySeconds,
            lapCount = laps.size
        )

        // Bottom Action Controls Container
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (timerState) {
                    TimerState.IDLE -> {
                        Button(
                            onClick = { viewModel.startTimerWithDelay() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .testTag("start_timer_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedDelaySeconds > 0) OrangePreparation else SleekBluePrimary
                            ),
                            shape = RoundedCornerShape(28.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedDelaySeconds > 0) Icons.Default.Timer else Icons.Default.PlayArrow,
                                contentDescription = "Start",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (selectedDelaySeconds > 0) "START (${selectedDelaySeconds}s DELAY)" else "START TIMER",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                letterSpacing = 1.sp,
                                color = Color.White
                            )
                        }
                    }

                    TimerState.RUNNING -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // LAP Button
                            Button(
                                onClick = { viewModel.recordLap() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("lap_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SleekBluePrimary),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = "Lap",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("LAP", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp, color = Color.White)
                            }

                            // PAUSE Button
                            Button(
                                onClick = { viewModel.pauseTimer() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("pause_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonStop),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Pause,
                                    contentDescription = "Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("PAUSE", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp, color = Color.White)
                            }
                        }
                    }

                    TimerState.PAUSED -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // RESUME
                            Button(
                                onClick = { viewModel.resumeTimer() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .testTag("resume_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RESUME", fontWeight = FontWeight.Black, color = Color.White)
                            }

                            // SAVE
                            Button(
                                onClick = { showSaveDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .testTag("save_session_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SleekBluePrimary),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SAVE", fontWeight = FontWeight.Black, color = Color.White)
                            }

                            // RESET
                            OutlinedButton(
                                onClick = { viewModel.resetTimer() },
                                modifier = Modifier
                                    .height(64.dp)
                                    .testTag("reset_button"),
                                shape = RoundedCornerShape(20.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset")
                            }
                        }
                    }

                    TimerState.COUNTDOWN -> {
                        // Managed via CountdownOverlay dialog popup
                    }
                }
            }
        }

        // Realtime Laps List
        LapList(laps = laps)
    }

    // Countdown Dialog Overlay
    if (timerState == TimerState.COUNTDOWN) {
        CountdownOverlay(
            secondsRemaining = countdownRemainingSeconds,
            onCancel = { viewModel.pauseTimer() }
        )
    }

    // Save Session Dialog
    if (showSaveDialog) {
        SaveSessionDialog(
            selectedPoolLength = selectedPoolLength,
            selectedStroke = selectedStroke,
            onPoolLengthChanged = { viewModel.selectedPoolLengthMeters.value = it },
            onStrokeChanged = { viewModel.selectedStrokeType.value = it },
            onSave = { notes ->
                viewModel.saveCurrentSession(notes) {
                    showSaveDialog = false
                }
            },
            onDismiss = {
                showSaveDialog = false
                viewModel.resetTimer()
            }
        )
    }
}

