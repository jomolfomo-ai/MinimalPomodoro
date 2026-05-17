package com.minimalpomodoro.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.minimalpomodoro.app.service.TimerController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TimerActionReceiver : BroadcastReceiver() {

    @Inject lateinit var timerController: TimerController

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            TimerNotificationManager.ACTION_SKIP -> timerController.skip()
            TimerNotificationManager.ACTION_START_NEXT -> timerController.startNextFromNotification()
        }
    }
}
