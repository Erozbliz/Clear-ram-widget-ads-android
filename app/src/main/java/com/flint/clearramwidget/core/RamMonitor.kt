package com.flint.clearramwidget.core

import android.app.ActivityManager
import android.content.Context
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class RamStats(
    val totalBytes: Long,
    val availableBytes: Long,
    val lowMemory: Boolean = false
) {
    val usedBytes: Long
        get() = max(0L, totalBytes - availableBytes)

    val usedPercent: Int
        get() = if (totalBytes > 0L) {
            ((usedBytes.toDouble() / totalBytes.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        } else {
            0
        }

    val usedGbFormatted: String
        get() = formatGb(usedBytes)

    val totalGbFormatted: String
        get() = formatGb(totalBytes)

    val availableMb: Long
        get() = availableBytes / BYTES_PER_MB

    companion object {
        const val BYTES_PER_MB = 1024L * 1024L
        const val BYTES_PER_GB = 1024.0 * 1024.0 * 1024.0

        fun formatGb(bytes: Long): String {
            val gb = max(0L, bytes).toDouble() / BYTES_PER_GB
            return String.format(Locale.FRANCE, "%.1f", gb)
        }

        fun calculateFreedMb(before: RamStats, after: RamStats): Long {
            val deltaBytes = after.availableBytes - before.availableBytes
            return max(0L, deltaBytes / BYTES_PER_MB)
        }
    }
}

class RamMonitor(private val context: Context) {

    fun getCurrentStats(): RamStats {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return RamStats(
            totalBytes = memoryInfo.totalMem,
            availableBytes = memoryInfo.availMem,
            lowMemory = memoryInfo.lowMemory
        )
    }
}
