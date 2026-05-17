package com.minimalpomodoro.app.util

import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.minimalpomodoro.app.domain.model.AlertSoundType
import com.minimalpomodoro.app.domain.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertFeedbackPlayer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun play(settings: UserSettings) {
        if (settings.vibrationEnabled) vibrate()
        if (!settings.soundEnabled) return
        when (settings.soundType) {
            AlertSoundType.BELL -> playTone(ToneGenerator.TONE_PROP_BEEP)
            AlertSoundType.CHIME -> playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD)
            AlertSoundType.TICK -> playTone(ToneGenerator.TONE_CDMA_ONE_MIN_BEEP)
            AlertSoundType.SYSTEM -> playSystemRingtone(settings.systemRingtoneUri)
        }
    }

    private fun playTone(tone: Int) {
        val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
        generator.startTone(tone, 400)
        generator.release()
    }

    private fun playSystemRingtone(uriString: String?) {
        val uri: Uri = uriString?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        RingtoneManager.getRingtone(context, uri)?.play()
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(120)
        }
    }
}
