package com.minimalpomodoro.app.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.minimalpomodoro.app.R
import com.minimalpomodoro.app.domain.model.TimerPhase
import com.minimalpomodoro.app.domain.model.TimerUiState
import com.minimalpomodoro.app.domain.model.UserSettings
import com.minimalpomodoro.app.domain.repository.SettingsRepository
import com.minimalpomodoro.app.presentation.MainActivity
import com.minimalpomodoro.app.service.TimerController
import com.minimalpomodoro.app.service.TimerEvent
import com.minimalpomodoro.app.service.TimerForegroundService
import com.minimalpomodoro.app.util.AlertFeedbackPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val alertPlayer: AlertFeedbackPlayer
) {
    private val notificationManager = NotificationManagerCompat.from(context)

    init {
        createChannels()
    }

    fun buildForegroundNotification(state: TimerUiState): Notification =
        buildTimerNotification(state)

    fun updateForegroundNotification(state: TimerUiState) {
        notificationManager.notify(
            TimerForegroundService.NOTIFICATION_ID,
            buildTimerNotification(state)
        )
    }

    fun showPhaseCompleteAlert(event: TimerEvent) {
        if (event !is TimerEvent.PhaseFinished) return
        val settings = runBlocking { settingsRepository.settings.first() }
        if (!settings.notificationsEnabled) {
            playFeedback(settings)
            return
        }

        val (title, body) = when (event.phase) {
            TimerPhase.FOCUS -> context.getString(R.string.notify_focus_done_title) to
                context.getString(R.string.notify_focus_done_body)
            TimerPhase.SHORT_BREAK, TimerPhase.LONG_BREAK -> context.getString(R.string.notify_break_done_title) to
                context.getString(R.string.notify_break_done_body)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERT)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent())
            .addAction(
                android.R.drawable.ic_media_next,
                context.getString(R.string.action_start_next),
                actionPendingIntent(ACTION_START_NEXT)
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                context.getString(R.string.action_skip),
                actionPendingIntent(ACTION_SKIP)
            )
            .build()

        notificationManager.notify(ALERT_NOTIFICATION_ID, notification)
        playFeedback(settings)
    }

    private fun playFeedback(settings: UserSettings) {
        alertPlayer.play(settings)
    }

    private fun buildTimerNotification(state: TimerUiState): Notification {
        val phaseLabel = phaseLabel(state.phase)
        val content = context.getString(
            R.string.timer_running,
            phaseLabel,
            state.formattedTime
        )
        return NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppPendingIntent())
            .setSilent(true)
            .build()
    }

    private fun phaseLabel(phase: TimerPhase): String = when (phase) {
        TimerPhase.FOCUS -> context.getString(R.string.phase_focus)
        TimerPhase.SHORT_BREAK -> context.getString(R.string.phase_short_break)
        TimerPhase.LONG_BREAK -> context.getString(R.string.phase_long_break)
    }

    private fun openAppPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionPendingIntent(action: String): PendingIntent {
        val intent = Intent(context, TimerActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context, action.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_TIMER,
                context.getString(R.string.channel_timer),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.channel_timer_desc)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ALERT,
                context.getString(R.string.channel_alert),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_alert_desc)
            }
        )
    }

    companion object {
        const val CHANNEL_TIMER = "timer_running"
        const val CHANNEL_ALERT = "timer_alert"
        const val ALERT_NOTIFICATION_ID = 1002
        const val ACTION_SKIP = "com.minimalpomodoro.ACTION_SKIP"
        const val ACTION_START_NEXT = "com.minimalpomodoro.ACTION_START_NEXT"
    }
}
