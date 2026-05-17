package com.minimalpomodoro.app.util

import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DayBounds @Inject constructor() {

    fun today(): Pair<Long, Long> = dayRange(0)

    fun dayRange(offsetDays: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return start to cal.timeInMillis
    }

    fun rangeForDaysBack(days: Int): Pair<Long, Long> {
        val endCal = Calendar.getInstance()
        endCal.add(Calendar.DAY_OF_YEAR, 1)
        endCal.set(Calendar.HOUR_OF_DAY, 0)
        endCal.set(Calendar.MINUTE, 0)
        endCal.set(Calendar.SECOND, 0)
        endCal.set(Calendar.MILLISECOND, 0)
        val end = endCal.timeInMillis

        val startCal = Calendar.getInstance()
        startCal.add(Calendar.DAY_OF_YEAR, -(days - 1))
        startCal.set(Calendar.HOUR_OF_DAY, 0)
        startCal.set(Calendar.MINUTE, 0)
        startCal.set(Calendar.SECOND, 0)
        startCal.set(Calendar.MILLISECOND, 0)
        return startCal.timeInMillis to end
    }
}
