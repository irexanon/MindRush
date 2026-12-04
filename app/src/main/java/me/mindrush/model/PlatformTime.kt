package me.mindrush.model

import java.util.Calendar

object PlatformTime {
    fun currentTimeMillis(): Long = System.currentTimeMillis()

    fun nanoTime(): Long = System.nanoTime()

    fun currentLocalDayEpochAndWeekday(): Pair<Long, Int> {
        val cal = Calendar.getInstance()
        val dayEpoch = (cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)) / (24L * 60L * 60L * 1000L)
        // Calendar.MONDAY = 2 .. Calendar.SATURDAY = 7, Calendar.SUNDAY = 1 -> map to 0=Mon .. 6=Sun
        val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        return dayEpoch to dow
    }
}
