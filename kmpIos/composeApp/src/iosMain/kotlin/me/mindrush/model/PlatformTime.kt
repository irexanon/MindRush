package me.mindrush.model

import platform.Foundation.NSDate
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.Foundation.secondsFromGMT
import platform.Foundation.timeIntervalSince1970

object PlatformTime {
    fun currentTimeMillis(): Long =
        (NSDate().timeIntervalSince1970 * 1000.0).toLong()

    fun nanoTime(): Long =
        (NSProcessInfo.processInfo.systemUptime * 1_000_000_000.0).toLong()

    fun currentLocalDayEpochAndWeekday(): Pair<Long, Int> {
        val nowSec = NSDate().timeIntervalSince1970.toLong()
        val offsetSec = NSTimeZone.localTimeZone.secondsFromGMT.toLong()
        val dayEpoch = (nowSec + offsetSec) / 86400L
        // 1970-01-01 (dayEpoch 0) was Thursday (index 3 where 0=Mon..6=Sun)
        val dow = ((dayEpoch % 7L + 3L + 7L) % 7L).toInt()
        return dayEpoch to dow
    }
}
