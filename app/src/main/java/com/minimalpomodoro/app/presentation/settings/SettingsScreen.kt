package com.minimalpomodoro.app.presentation.settings

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minimalpomodoro.app.R
import com.minimalpomodoro.app.domain.model.AccentColor
import com.minimalpomodoro.app.domain.model.AlertSoundType
import com.minimalpomodoro.app.domain.model.ThemeMode

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()
    val ringtonePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<android.net.Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            viewModel.setSystemRingtone(uri?.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle(stringResource(R.string.settings_timer))
        MinuteSlider(
            label = stringResource(R.string.settings_focus),
            value = settings.focusMinutes,
            onValueChange = viewModel::setFocusMinutes
        )
        MinuteSlider(
            label = stringResource(R.string.settings_short_break),
            value = settings.shortBreakMinutes,
            onValueChange = viewModel::setShortBreak
        )
        MinuteSlider(
            label = stringResource(R.string.settings_long_break),
            value = settings.longBreakMinutes,
            onValueChange = viewModel::setLongBreak
        )
        MinuteSlider(
            label = stringResource(R.string.settings_long_interval),
            value = settings.longBreakInterval,
            range = 1f..12f,
            onValueChange = viewModel::setInterval
        )
        ToggleRow(stringResource(R.string.settings_auto_start), settings.autoStartNextPhase, viewModel::setAutoStart)

        SectionTitle(stringResource(R.string.settings_notifications))
        ToggleRow(stringResource(R.string.settings_notifications_enable), settings.notificationsEnabled, viewModel::setNotifications)
        ToggleRow(stringResource(R.string.settings_sound), settings.soundEnabled, viewModel::setSound)
        ToggleRow(stringResource(R.string.settings_vibration), settings.vibrationEnabled, viewModel::setVibration)
        SoundTypeChips(settings.soundType, viewModel::setSoundType)
        if (settings.soundType == AlertSoundType.SYSTEM) {
            TextButton(
                onClick = {
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        settings.systemRingtoneUri?.let {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, android.net.Uri.parse(it))
                        }
                    }
                    ringtonePicker.launch(intent)
                }
            ) {
                Text(stringResource(R.string.sound_system))
            }
        }

        SectionTitle(stringResource(R.string.settings_appearance))
        ThemeChips(settings.themeMode, viewModel::setTheme)
        AccentChips(settings.accentColor, viewModel::setAccent)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun MinuteSlider(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float> = 1f..120f,
    onValueChange: (Int) -> Unit
) {
    Column {
        Text("$label · ${stringResource(R.string.minutes_format, value)}")
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range,
            steps = (range.endInclusive - range.start).toInt() - 2
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun ThemeChips(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                label = {
                    Text(
                        when (mode) {
                            ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                            ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                            ThemeMode.DARK -> stringResource(R.string.theme_dark)
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun SoundTypeChips(selected: AlertSoundType, onSelect: (AlertSoundType) -> Unit) {
    Text(stringResource(R.string.settings_sound_type))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AlertSoundType.entries.forEach { type ->
            FilterChip(
                selected = selected == type,
                onClick = { onSelect(type) },
                label = {
                    Text(
                        when (type) {
                            AlertSoundType.BELL -> stringResource(R.string.sound_bell)
                            AlertSoundType.CHIME -> stringResource(R.string.sound_chime)
                            AlertSoundType.TICK -> stringResource(R.string.sound_tick)
                            AlertSoundType.SYSTEM -> stringResource(R.string.sound_system)
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun AccentChips(selected: AccentColor, onSelect: (AccentColor) -> Unit) {
    Text(stringResource(R.string.settings_accent))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AccentColor.entries.forEach { color ->
            FilterChip(
                selected = selected == color,
                onClick = { onSelect(color) },
                label = { Text(accentLabel(color), color = Color(color.hex)) }
            )
        }
    }
}

@Composable
private fun accentLabel(color: AccentColor): String = when (color) {
    AccentColor.TOMATO -> stringResource(R.string.color_tomato)
    AccentColor.OCEAN -> stringResource(R.string.color_ocean)
    AccentColor.FOREST -> stringResource(R.string.color_forest)
    AccentColor.SUNSET -> stringResource(R.string.color_sunset)
    AccentColor.GRAPE -> stringResource(R.string.color_grape)
}
