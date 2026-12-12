package com.flint.clearramwidget.core

import org.junit.Assert.assertEquals
import org.junit.Test

class RamMonitorTest {

    @Test
    fun `usedPercent calculates expected percentage`() {
        val total = 8L * 1024 * 1024 * 1024
        val avail = 2L * 1024 * 1024 * 1024
        val stats = RamStats(totalBytes = total, availableBytes = avail)

        assertEquals(75, stats.usedPercent)
        assertEquals("6,0", stats.usedGbFormatted)
        assertEquals("8,0", stats.totalGbFormatted)
    }

    @Test
    fun `calculateFreedMb returns positive delta and clamps negative to zero`() {
        val before = RamStats(
            totalBytes = 8L * 1024 * 1024 * 1024,
            availableBytes = 2_000L * RamStats.BYTES_PER_MB
        )
        val afterMoreFree = RamStats(
            totalBytes = 8L * 1024 * 1024 * 1024,
            availableBytes = 2_450L * RamStats.BYTES_PER_MB
        )
        val afterLessFree = RamStats(
            totalBytes = 8L * 1024 * 1024 * 1024,
            availableBytes = 1_900L * RamStats.BYTES_PER_MB
        )

        assertEquals(450L, RamStats.calculateFreedMb(before, afterMoreFree))
        assertEquals(0L, RamStats.calculateFreedMb(before, afterLessFree))
    }
}
