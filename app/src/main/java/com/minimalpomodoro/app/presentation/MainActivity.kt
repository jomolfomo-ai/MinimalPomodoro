package com.minimalpomodoro.app.presentation

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.minimalpomodoro.app.R
import com.minimalpomodoro.app.presentation.settings.SettingsViewModel
import com.minimalpomodoro.app.presentation.settings.SettingsScreen
import com.minimalpomodoro.app.presentation.stats.StatsScreen
import com.minimalpomodoro.app.presentation.task.TaskScreen
import com.minimalpomodoro.app.presentation.theme.PomodoroTheme
import com.minimalpomodoro.app.presentation.timer.TimerScreen
import dagger.hilt.android.AndroidEntryPoint

enum class PomodoroTab { TIMER, TASKS, STATS, SETTINGS }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            PomodoroApp()
        }
    }
}

@Composable
fun PomodoroApp(settingsViewModel: SettingsViewModel = hiltViewModel()) {
    val settings by settingsViewModel.settings.collectAsState()
    var tab = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(PomodoroTab.TIMER) }

    PomodoroTheme(themeMode = settings.themeMode, accent = settings.accentColor) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    PomodoroTab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab.value == item,
                            onClick = { tab.value = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        PomodoroTab.TIMER -> Icons.Outlined.Timer
                                        PomodoroTab.TASKS -> Icons.Outlined.TaskAlt
                                        PomodoroTab.STATS -> Icons.Outlined.BarChart
                                        PomodoroTab.SETTINGS -> Icons.Outlined.Settings
                                    },
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(
                                    when (item) {
                                        PomodoroTab.TIMER -> stringResource(R.string.tab_timer)
                                        PomodoroTab.TASKS -> stringResource(R.string.tab_tasks)
                                        PomodoroTab.STATS -> stringResource(R.string.tab_stats)
                                        PomodoroTab.SETTINGS -> stringResource(R.string.tab_settings)
                                    }
                                )
                            }
                        )
                    }
                }
            }
        ) { padding ->
            Crossfade(
                targetState = tab.value,
                animationSpec = tween(200),
                modifier = Modifier.padding(padding),
                label = "tabCrossfade"
            ) { current ->
                when (current) {
                    PomodoroTab.TIMER -> TimerScreen()
                    PomodoroTab.TASKS -> TaskScreen()
                    PomodoroTab.STATS -> StatsScreen()
                    PomodoroTab.SETTINGS -> SettingsScreen()
                }
            }
        }
    }
}
