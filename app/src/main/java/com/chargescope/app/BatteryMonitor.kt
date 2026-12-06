package com.chargescope.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat

class BatteryMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val batteryManager =
        appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val handler = Handler(Looper.getMainLooper())

    private var listener: ((BatteryInfo) -> Unit)? = null
    private var receiverRegistered = false
    private var lastBatteryIntent: Intent? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            lastBatteryIntent = intent
            publish(intent)
        }
    }

    private val refreshTask = object : Runnable {
        override fun run() {
            lastBatteryIntent?.let { publish(it) }
            handler.postDelayed(this, 2_000L)
        }
    }

    fun start(onUpdate: (BatteryInfo) -> Unit) {
        listener = onUpdate
        if (!receiverRegistered) {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            lastBatteryIntent = ContextCompat.registerReceiver(
                appContext, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiverRegistered = true
        }
        lastBatteryIntent?.let { publish(it) }
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    fun stop() {
        handler.removeCallbacks(refreshTask)
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(receiver) }
            receiverRegistered = false
        }
        listener = null
        lastBatteryIntent = null
    }

    // Termux uses getIntProperty() for current and charge-counter readings.
    // getLongProperty() can report these as unavailable on some devices.
    private fun readIntProperty(property: Int): Long? = runCatching {
        batteryManager.getIntProperty(property)
            .takeUnless { it == Int.MIN_VALUE }
            ?.toLong()
    }.getOrNull()

    private fun publish(intent: Intent) {
        val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val percentage = if (rawLevel >= 0 && scale > 0) {
            ((rawLevel * 100f) / scale).toInt().coerceIn(0, 100)
        } else 0

        listener?.invoke(
            BatteryInfo(
                level = percentage,
                voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
                temperatureC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f,
                currentNowUa = readIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW),
                currentAverageUa = readIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE),
                chargeCounterUah = readIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER),
                plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
                status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, 1),
                health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, 0)
            )
        )
    }
}
