package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SwimDatabase
import com.example.data.SwimLap
import com.example.data.SwimRepository
import com.example.data.SwimSession
import com.example.data.SwimSessionWithLaps
import com.example.util.AudioFeedbackManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TimerState {
    IDLE,
    COUNTDOWN,  // Delayed start active! (e.g. 5, 4, 3, 2, 1)
    RUNNING,    // Main stopwatch actively running
    PAUSED      // Main stopwatch paused
}

data class LapInfo(
    val lapNumber: Int,
    val lapTimeMillis: Long,
    val totalTimeMillis: Long,
    val isBestLap: Boolean = false
)

class SwimTimerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SwimRepository
    val audioManager: AudioFeedbackManager

    init {
        val db = SwimDatabase.getInstance(application)
        repository = SwimRepository(db.swimDao())
        audioManager = AudioFeedbackManager(application)
    }

    val savedSessions: StateFlow<List<SwimSessionWithLaps>> = repository.allSessionsWithLaps
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // State Variables
    private val _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _selectedDelaySeconds = MutableStateFlow(5) // Default 5 seconds delay
    val selectedDelaySeconds: StateFlow<Int> = _selectedDelaySeconds.asStateFlow()

    private val _countdownRemainingSeconds = MutableStateFlow(0)
    val countdownRemainingSeconds: StateFlow<Int> = _countdownRemainingSeconds.asStateFlow()

    private val _elapsedTimeMillis = MutableStateFlow(0L)
    val elapsedTimeMillis: StateFlow<Long> = _elapsedTimeMillis.asStateFlow()

    private val _laps = MutableStateFlow<List<LapInfo>>(emptyList())
    val laps: StateFlow<List<LapInfo>> = _laps.asStateFlow()

    // Preferences & Settings
    val isSoundEnabled = MutableStateFlow(true)
    val isVibrationEnabled = MutableStateFlow(true)
    val isVoiceCountdown = MutableStateFlow(false)

    // Swim Session details for saving
    val selectedPoolLengthMeters = MutableStateFlow(25) // 25m, 50m
    val selectedStrokeType = MutableStateFlow("Freestyle") // Freestyle, Breaststroke, Backstroke, Butterfly

    private var stopwatchJob: Job? = null
    private var countdownJob: Job? = null

    private var startTimeMillis: Long = 0L
    private var accumulatedTimeMillis: Long = 0L
    private var lastLapTotalTimeMillis: Long = 0L

    fun setDelaySeconds(seconds: Int) {
        if (_timerState.value == TimerState.IDLE) {
            _selectedDelaySeconds.value = seconds.coerceIn(0, 60)
        }
    }

    /**
     * User taps Start!
     * If selectedDelaySeconds > 0, enters COUNTDOWN state first.
     * When countdown reaches 0, transitions to RUNNING state.
     */
    fun startTimerWithDelay() {
        if (_timerState.value == TimerState.RUNNING || _timerState.value == TimerState.COUNTDOWN) return

        val delaySecs = _selectedDelaySeconds.value

        if (delaySecs > 0) {
            // Start Countdown
            _timerState.value = TimerState.COUNTDOWN
            _countdownRemainingSeconds.value = delaySecs

            countdownJob?.cancel()
            countdownJob = viewModelScope.launch {
                var remaining = delaySecs
                while (remaining > 0) {
                    audioManager.triggerCountdownTick(remaining)
                    delay(1000)
                    remaining--
                    _countdownRemainingSeconds.value = remaining
                }

                // Countdown finished! Trigger GO signal and start main stopwatch immediately
                audioManager.triggerGoSignal()
                startStopwatchNow()
            }
        } else {
            // Instant start without delay
            audioManager.triggerGoSignal()
            startStopwatchNow()
        }
    }

    /**
     * Directly starts the main precision stopwatch logic.
     */
    private fun startStopwatchNow() {
        _timerState.value = TimerState.RUNNING
        startTimeMillis = System.currentTimeMillis() - accumulatedTimeMillis

        stopwatchJob?.cancel()
        stopwatchJob = viewModelScope.launch {
            while (_timerState.value == TimerState.RUNNING) {
                _elapsedTimeMillis.value = System.currentTimeMillis() - startTimeMillis
                delay(16) // ~60fps refresh rate for smooth millisecond display
            }
        }
    }

    fun pauseTimer() {
        if (_timerState.value == TimerState.RUNNING) {
            _timerState.value = TimerState.PAUSED
            accumulatedTimeMillis = _elapsedTimeMillis.value
            stopwatchJob?.cancel()
        } else if (_timerState.value == TimerState.COUNTDOWN) {
            // Cancel countdown and go back to IDLE
            countdownJob?.cancel()
            _timerState.value = TimerState.IDLE
            _countdownRemainingSeconds.value = 0
        }
    }

    fun resumeTimer() {
        if (_timerState.value == TimerState.PAUSED) {
            startStopwatchNow()
        }
    }

    fun recordLap() {
        if (_timerState.value != TimerState.RUNNING) return

        val currentTotal = _elapsedTimeMillis.value
        val lapTime = currentTotal - lastLapTotalTimeMillis
        lastLapTotalTimeMillis = currentTotal

        audioManager.triggerLapSignal()

        val currentList = _laps.value.toMutableList()
        val nextLapNum = currentList.size + 1

        val newLap = LapInfo(
            lapNumber = nextLapNum,
            lapTimeMillis = lapTime,
            totalTimeMillis = currentTotal
        )

        currentList.add(0, newLap) // Prepend newest lap at top

        // Calculate best lap
        val bestLapTime = currentList.minOf { it.lapTimeMillis }
        val updatedList = currentList.map { lap ->
            lap.copy(isBestLap = lap.lapTimeMillis == bestLapTime)
        }

        _laps.value = updatedList
    }

    fun resetTimer() {
        countdownJob?.cancel()
        stopwatchJob?.cancel()
        _timerState.value = TimerState.IDLE
        _elapsedTimeMillis.value = 0L
        _countdownRemainingSeconds.value = 0
        accumulatedTimeMillis = 0L
        lastLapTotalTimeMillis = 0L
        _laps.value = emptyList()
    }

    fun toggleSound(enabled: Boolean) {
        isSoundEnabled.value = enabled
        audioManager.isSoundEnabled = enabled
    }

    fun toggleVibration(enabled: Boolean) {
        isVibrationEnabled.value = enabled
        audioManager.isVibrationEnabled = enabled
    }

    fun toggleVoiceCountdown(enabled: Boolean) {
        isVoiceCountdown.value = enabled
        audioManager.isVoiceCountdownEnabled = enabled
    }

    fun saveCurrentSession(notes: String = "", onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val totalTime = _elapsedTimeMillis.value
            if (totalTime <= 0) return@launch

            val currentLaps = _laps.value
            val lapCount = currentLaps.size
            val bestLap = if (currentLaps.isNotEmpty()) currentLaps.minOf { it.lapTimeMillis } else totalTime
            val avgLap = if (lapCount > 0) totalTime / lapCount else totalTime

            val session = SwimSession(
                totalTimeMillis = totalTime,
                startDelaySeconds = _selectedDelaySeconds.value,
                lapCount = lapCount,
                bestLapMillis = bestLap,
                averageLapMillis = avgLap,
                poolLengthMeters = selectedPoolLengthMeters.value,
                strokeType = selectedStrokeType.value,
                notes = notes
            )

            val lapEntities = currentLaps.map {
                SwimLap(
                    sessionId = 0, // set by DAO
                    lapNumber = it.lapNumber,
                    lapTimeMillis = it.lapTimeMillis,
                    totalTimeMillis = it.totalTimeMillis
                )
            }

            repository.saveSwimSession(session, lapEntities)
            resetTimer()
            onComplete()
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
