package com.onyx.chargeservice.data

import kotlin.math.roundToInt

enum class ChargingSpeed(
    val label: String,
    val amps: Float,
    val wiredCurrMicroAmps: Int,
) {
    SLOW(
        label = "Slow",
        amps = 3.0f,
        wiredCurrMicroAmps = 3_000_000,
    ),
    FAST(
        label = "Fast",
        amps = 6.6f,
        wiredCurrMicroAmps = 6_600_000,
    ),
    TURBO(
        label = "Turbo",
        amps = 15.6f,
        wiredCurrMicroAmps = 0,
    );
}

data class BatteryTelemetry(
    val percent: Int = 43,
    val currentMa: Int = -540,
    val tempCelsius: Float = 35.9f,
    val chargeFullMah: Int = 6500,
    val isPluggedIn: Boolean = false,
    val isCharging: Boolean = false,
    val isBypassActive: Boolean = false,
    val bypassToggleOn: Boolean = false,
    val wiredChgCurrMicroAmps: Int = 0,
    val statusText: String = "On battery",
)

object OnyxSysfs {
    const val WIRED_CHG_CURR = "/sys/class/xm_power/charger/charger_thermal/wired_chg_curr"
    const val SMART_NIGHT = "/sys/class/xm_power/charger/smart_charge/smart_night"
    const val USB_ONLINE = "/sys/class/power_supply/usb/online"
    const val BATTERY_CAPACITY = "/sys/class/power_supply/battery/capacity"
    const val BATTERY_TEMP = "/sys/class/power_supply/battery/temp"
    const val BATTERY_CURRENT_NOW = "/sys/class/power_supply/battery/current_now"
    const val BATTERY_STATUS = "/sys/class/power_supply/battery/status"
    const val BATTERY_CHARGE_FULL = "/sys/class/power_supply/battery/charge_full"
    const val BATTERY_CHARGE_FULL_DESIGN = "/sys/class/power_supply/battery/charge_full_design"
}

/**
 * Rough time-to-full estimate accounting for CC/CV taper above 80%.
 */
fun estimateMinutesToFull(percent: Int, chargeFullMah: Int, amps: Float): Int {
    val soc = percent.coerceIn(0, 100)
    if (soc >= 100 || amps <= 0.1f || chargeFullMah <= 0) return 0
    val ma = amps * 1000f
    // Split remaining charge into CC region (<=80%) and CV taper region (>80%)
    val ccPercent = (80 - soc).coerceAtLeast(0)
    val cvPercent = (100 - maxOf(soc, 80)).coerceAtLeast(0)
    val ccHours = (chargeFullMah * (ccPercent / 100f)) / ma
    val cvEffectiveMa = minOf(ma * 0.45f, 3500f).coerceAtLeast(800f)
    val cvHours = (chargeFullMah * (cvPercent / 100f)) / cvEffectiveMa
    return ((ccHours + cvHours) * 60f).roundToInt().coerceAtLeast(1)
}

fun formatEta(minutes: Int, prefix: String = "~"): String {
    if (minutes <= 0) return "Full"
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${prefix}${h}h ${m}m"
        h > 0 -> "${prefix}${h}h"
        else -> "${prefix}${m}m"
    }
}
