package com.chargescope.app

import kotlin.math.abs
import kotlin.math.ceil

object ChargeEstimator {
    fun estimateMinutes(
        level: Int,
        currentNowUa: Long?,
        capacityMah: Int,
        taperBuffer: Double = 1.7
    ): Long? {
        val safeLevel = level.coerceIn(0, 100)
        if (safeLevel >= 100) return 0L
        if (capacityMah <= 0 || taperBuffer < 1.0) return null
        if (currentNowUa == null || currentNowUa == Long.MIN_VALUE) return null

        val currentMa = abs(currentNowUa.toDouble()) / 1000.0
        if (!currentMa.isFinite() || currentMa < 25.0) return null

        val normalPercent = (80 - safeLevel).coerceAtLeast(0)
        val taperPercent = (100 - maxOf(safeLevel, 80)).coerceAtLeast(0)
        val normalMah = capacityMah * (normalPercent / 100.0)
        val taperMah = capacityMah * (taperPercent / 100.0)

        val normalHours = normalMah / currentMa
        val taperHours = (taperMah / currentMa) * taperBuffer
        val totalMinutes = (normalHours + taperHours) * 60.0

        return if (totalMinutes.isFinite()) ceil(totalMinutes).toLong() else null
    }
}
