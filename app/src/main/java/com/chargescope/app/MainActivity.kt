package com.chargescope.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

private val Ink = Color(0xFF0B1118)
private val Panel = Color(0xFF151F2A)
private val PanelRaised = Color(0xFF1D2A37)
private val Accent = Color(0xFFFFC66D)
private val MainText = Color(0xFFF2F4F5)
private val SecondaryText = Color(0xFF9AA8B5)
private val DividerColor = Color(0xFF293746)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
                    ChargeScopeDashboard(applicationContext)
                }
            }
        }
    }
}

@Composable
private fun ChargeScopeDashboard(context: Context) {
    val monitor = remember { BatteryMonitor(context) }
    val preferences = remember {
        context.getSharedPreferences("chargescope_settings", Context.MODE_PRIVATE)
    }
    var battery by remember { mutableStateOf(BatteryInfo()) }
    var capacityText by rememberSaveable {
        mutableStateOf(preferences.getInt("capacity_mah", 5000).toString())
    }

    val capacityMah = capacityText.toIntOrNull()?.takeIf { it in 500..20000 } ?: 5000
    val etaMinutes = if (battery.isCharging) {
        ChargeEstimator.estimateMinutes(
            level = battery.level,
            currentNowUa = battery.currentNowUa,
            capacityMah = capacityMah
        )
    } else null

    val currentMa = battery.currentNowUa?.let { abs(it.toDouble()) / 1000.0 }
    val averageMa = battery.currentAverageUa?.let { abs(it.toDouble()) / 1000.0 }

    DisposableEffect(monitor) {
        monitor.start { battery = it }
        onDispose { monitor.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Header(battery)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                BatteryGauge(level = battery.level, modifier = Modifier.size(142.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        battery.statusLabel.uppercase(),
                        color = if (battery.isCharging) Accent else SecondaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        when {
                            battery.isFull -> "Ready to go."
                            battery.isCharging && etaMinutes != null -> formatDuration(etaMinutes)
                            battery.isCharging -> "Calculating…"
                            battery.isPluggedIn -> "Power connected"
                            else -> "Running on battery"
                        },
                        color = MainText,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 25.sp
                    )
                    Text(
                        when {
                            battery.isFull -> "Charge complete"
                            battery.isCharging -> "Estimated time to full"
                            else -> "Connect a charger to estimate"
                        },
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        SectionHeading("LIVE TELEMETRY", "Refreshes every 2 seconds")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricTile(
                "CHARGING CURRENT",
                currentMa?.let { formatCurrent(it) } ?: "Unavailable",
                "Instantaneous",
                Modifier.weight(1f)
            )
            MetricTile(
                "VOLTAGE",
                if (battery.voltageMv > 0) battery.voltageMv.toString() + " mV" else "Unavailable",
                "Battery voltage",
                Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricTile(
                "POWER SOURCE",
                battery.powerSource,
                if (battery.isPluggedIn) "External power" else "Not connected",
                Modifier.weight(1f)
            )
            MetricTile(
                "TEMPERATURE",
                if (battery.temperatureC > 0f) "%.1f °C".format(battery.temperatureC) else "Unavailable",
                "Battery sensor",
                Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                SectionHeading("BATTERY PROFILE", "Used for time estimates")
                Text(
                    "Rated capacity",
                    color = MainText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { value ->
                        val digits = value.filter(Char::isDigit).take(5)
                        capacityText = digits
                        digits.toIntOrNull()?.takeIf { it in 500..20000 }?.let {
                            preferences.edit().putInt("capacity_mah", it).apply()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    suffix = { Text("mAh", color = SecondaryText) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MainText,
                        unfocusedTextColor = MainText,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = DividerColor,
                        cursorColor = Accent,
                        focusedContainerColor = PanelRaised,
                        unfocusedContainerColor = PanelRaised
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                Text(
                    "Defaulted to 5,000 mAh for your Huawei Y6p. A 1.7× buffer is applied to the remaining charge above 80%.",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeading("MORE DETAILS", "Hardware-reported values")
                DetailRow("Average current", averageMa?.let { formatCurrent(it) } ?: "Unavailable")
                DetailRow(
                    "Charge counter",
                    battery.chargeCounterUah?.let { (it / 1000L).toString() + " mAh" } ?: "Unavailable"
                )
                DetailRow("Battery health", battery.healthLabel)
                DetailRow("Charging state", battery.statusLabel)
            }
        }

        Text(
            "CHARGESCOPE  /  LOCAL DEVICE MONITOR",
            color = SecondaryText,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 10.dp)
        )
    }
}

@Composable
private fun Header(battery: BatteryInfo) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                "ChargeScope",
                color = MainText,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )
            Text(
                "BATTERY INTELLIGENCE",
                color = SecondaryText,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (battery.isCharging) Color(0xFF3A3022) else PanelRaised)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                if (battery.isCharging) "● LIVE" else "● MONITOR",
                color = if (battery.isCharging) Accent else SecondaryText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
        }
    }
}

@Composable
private fun BatteryGauge(level: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            drawArc(
                color = DividerColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = Accent,
                startAngle = -90f,
                sweepAngle = 360f * level.coerceIn(0, 100) / 100f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                level.coerceIn(0, 100).toString() + "%",
                color = MainText,
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp
            )
            Text("BATTERY", color = SecondaryText, fontSize = 9.sp, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = MainText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Text(subtitle, color = SecondaryText, fontSize = 10.sp)
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    note: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                label,
                color = SecondaryText,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                minLines = 2
            )
            Text(
                value,
                color = MainText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(note, color = SecondaryText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = SecondaryText, fontSize = 13.sp)
        Text(value, color = MainText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

private fun formatCurrent(milliamps: Double): String =
    if (milliamps >= 1000) "%.2f A".format(milliamps / 1000.0)
    else "%.0f mA".format(milliamps)

private fun formatDuration(minutes: Long): String {
    if (minutes <= 0L) return "Almost full"
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        hours.toString() + "h " + remainingMinutes + "m"
    } else {
        remainingMinutes.toString() + " min"
    }
}
