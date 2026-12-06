package com.chargescope.app

data class BatteryInfo(
    val level: Int = 0,
    val voltageMv: Int = 0,
    val temperatureC: Float = 0f,
    val currentNowUa: Long? = null,
    val currentAverageUa: Long? = null,
    val chargeCounterUah: Long? = null,
    val plugged: Int = 0,
    val status: Int = 1,
    val health: Int = 0
) {
    val isPluggedIn: Boolean get() = plugged != 0
    val isCharging: Boolean get() = status == 2
    val isFull: Boolean get() = status == 5

    val powerSource: String
        get() = when (plugged) {
            1 -> "AC adapter"
            2 -> "USB"
            4 -> "Wireless"
            8 -> "Dock"
            else -> if (isPluggedIn) "External power" else "Battery"
        }

    val statusLabel: String
        get() = when (status) {
            2 -> "Charging"
            3 -> "Discharging"
            4 -> "Not charging"
            5 -> "Fully charged"
            else -> "Status unavailable"
        }

    val healthLabel: String
        get() = when (health) {
            2 -> "Good"
            3 -> "Overheating"
            4 -> "Needs attention"
            5 -> "Over voltage"
            6 -> "Unspecified failure"
            7 -> "Cold"
            else -> "Unknown"
        }
}
