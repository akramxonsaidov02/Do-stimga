package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import java.util.Locale

class AudioFeedbackManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var toneGenerator: ToneGenerator? = null
    private var vibrator: Vibrator? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    var isSoundEnabled: Boolean = true
    var isVibrationEnabled: Boolean = true
    var isVoiceCountdownEnabled: Boolean = false // If true, speaks "3, 2, 1, GO!"

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        @Suppress("DEPRECATION")
        vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

        try {
            textToSpeech = TextToSpeech(context, this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale.US)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsReady = true
            }
        }
    }

    /**
     * Called on each countdown second (e.g., 5, 4, 3, 2, 1)
     */
    fun triggerCountdownTick(secondsRemaining: Int) {
        if (isSoundEnabled) {
            if (isVoiceCountdownEnabled && isTtsReady && secondsRemaining in 1..5) {
                speakText(secondsRemaining.toString())
            } else {
                try {
                    // Standard countdown beep
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        if (isVibrationEnabled) {
            vibratePulse(80)
        }
    }

    /**
     * Called when countdown hits 0 (GO / TAKE OFF!)
     */
    fun triggerGoSignal() {
        if (isSoundEnabled) {
            if (isVoiceCountdownEnabled && isTtsReady) {
                speakText("GO!")
            } else {
                try {
                    // Loud long high pitch tone for start signal
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 400)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        if (isVibrationEnabled) {
            vibratePulse(400)
        }
    }

    /**
     * Called on lap press
     */
    fun triggerLapSignal() {
        if (isSoundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 80)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (isVibrationEnabled) {
            vibratePulse(50)
        }
    }

    private fun speakText(text: String) {
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "CountdownUtterance")
    }

    private fun vibratePulse(durationMs: Long) {
        vibrator?.let { v ->
            if (v.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(durationMs)
                }
            }
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
