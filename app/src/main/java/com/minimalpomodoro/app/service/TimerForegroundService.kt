package com.minimalpomodoro.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import com.minimalpomodoro.app.domain.model.TimerRunState
import com.minimalpomodoro.app.notification.TimerNotificationManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TimerForegroundService : Service() {

    @Inject lateinit var timerController: TimerController
    @Inject lateinit var notificationManager: TimerNotificationManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val notification = notificationManager.buildForegroundNotification(
            timerController.state.value
        )
        startForeground(NOTIFICATION_ID, notification)

        observeState()
        startTickLoop()
        return START_STICKY
    }

    private fun observeState() {
        serviceScope.launch {
            timerController.state.collectLatest { state ->
                notificationManager.updateForegroundNotification(state)
                if (state.runState == TimerRunState.IDLE &&
                    state.remainingSeconds == state.totalSeconds
                ) {
                    // 保持前台直到显式停止，避免后台被杀
                }
            }
        }
        serviceScope.launch {
            timerController.events.collect { event ->
                notificationManager.showPhaseCompleteAlert(event)
            }
        }
    }

    private fun startTickLoop() {
        tickJob?.cancel()
        tickJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                timerController.tick()
            }
        }
    }

    override fun onDestroy() {
        tickJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.minimalpomodoro.STOP_TIMER_SERVICE"

        fun start(context: Context) {
            context.startForegroundService(
                Intent(context, TimerForegroundService::class.java)
            )
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, TimerForegroundService::class.java).apply {
                    action = ACTION_STOP
                }
            )
        }
    }
}
