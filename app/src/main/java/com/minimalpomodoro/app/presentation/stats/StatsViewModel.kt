package com.minimalpomodoro.app.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalpomodoro.app.domain.model.DailyStats
import com.minimalpomodoro.app.domain.model.PomodoroSession
import com.minimalpomodoro.app.domain.model.TodaySummary
import com.minimalpomodoro.app.domain.usecase.GetDailyStatsUseCase
import com.minimalpomodoro.app.domain.usecase.GetTodaySummaryUseCase
import com.minimalpomodoro.app.domain.usecase.ObserveSessionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StatsRange { WEEK, MONTH }

data class StatsScreenState(
    val today: TodaySummary = TodaySummary(0, 0, 0),
    val range: StatsRange = StatsRange.WEEK,
    val chartData: List<DailyStats> = emptyList(),
    val sessions: List<PomodoroSession> = emptyList(),
    val isRefreshing: Boolean = false
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getTodaySummary: GetTodaySummaryUseCase,
    observeSessions: ObserveSessionsUseCase,
    private val getDailyStats: GetDailyStatsUseCase
) : ViewModel() {

    private val range = MutableStateFlow(StatsRange.WEEK)
    private val chartData = MutableStateFlow<List<DailyStats>>(emptyList())
    private val todaySummary = MutableStateFlow(TodaySummary(0, 0, 0))
    private val refreshing = MutableStateFlow(false)

    val uiState: StateFlow<StatsScreenState> = combine(
        todaySummary,
        range,
        chartData,
        observeSessions(),
        refreshing
    ) { today, r, chart, sessions, isRefreshing ->
        StatsScreenState(today, r, chart, sessions, isRefreshing)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsScreenState())

    init {
        refresh()
    }

    fun setRange(r: StatsRange) {
        range.value = r
        loadChart()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshing.value = true
            todaySummary.value = getTodaySummary()
            loadChart()
            refreshing.value = false
        }
    }

    private fun loadChart() {
        viewModelScope.launch {
            val days = if (range.value == StatsRange.WEEK) 7 else 30
            chartData.value = getDailyStats(days)
        }
    }
}
