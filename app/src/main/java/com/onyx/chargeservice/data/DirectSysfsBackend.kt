package com.onyx.chargeservice.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.abs

/**
 * Direct sysfs backend for ROM integration (requires android.uid.system + SELinux perms).
 */
class DirectSysfsBackend : ChargingBackend {

    override suspend fun readTelemetry(): Result<BatteryTelemetry> = withContext(Dispatchers.IO) {
        runCatching {
            val percent = readOneLine(OnyxSysfs.BATTERY_CAPACITY)?.toIntOrNull() ?: 0
            val tempCelsius = (readOneLine(OnyxSysfs.BATTERY_TEMP)?.toIntOrNull() ?: 0) / 10f
            val currentMicroAmps = readOneLine(OnyxSysfs.BATTERY_CURRENT_NOW)?.toLongOrNull() ?: 0L
            val statusRaw = readOneLine(OnyxSysfs.BATTERY_STATUS)?.ifEmpty { "Unknown" } ?: "Unknown"
            val wiredCurr = readOneLine(OnyxSysfs.WIRED_CHG_CURR)?.toIntOrNull() ?: 0
            // Inverted polarity on onyx: 1 = bypass / stop charging, 0 = normal charging.
            val bypassToggleOn = readOneLine(OnyxSysfs.SMART_NIGHT) == "1"
            val chargeFullRaw = (readOneLine(OnyxSysfs.BATTERY_CHARGE_FULL)
                ?: readOneLine(OnyxSysfs.BATTERY_CHARGE_FULL_DESIGN))?.toIntOrNull() ?: 6_500_000
            val chargeFullMah = if (chargeFullRaw > 100_000) chargeFullRaw / 1000 else chargeFullRaw
            val usbOnline = readOneLine(OnyxSysfs.USB_ONLINE) == "1"

            val bypassActive = bypassToggleOn && usbOnline
            val isCharging = usbOnline && !bypassActive && statusRaw.equals("Charging", ignoreCase = true)

            val currentMaAbs = (abs(currentMicroAmps) / 1000L).toInt()
            val currentMa = when {
                isCharging -> currentMaAbs
                bypassActive -> if (currentMaAbs < 25) 0 else -currentMaAbs
                usbOnline && statusRaw.equals("Full", ignoreCase = true) -> 0
                else -> if (currentMaAbs == 0) 0 else -currentMaAbs
            }

            val statusText = when {
                bypassActive -> "Bypass active"
                isCharging -> "Charging"
                usbOnline && statusRaw.equals("Full", ignoreCase = true) -> "Full"
                else -> "On battery"
            }

            BatteryTelemetry(
                percent = percent,
                currentMa = currentMa,
                tempCelsius = tempCelsius,
                chargeFullMah = chargeFullMah,
                isPluggedIn = usbOnline,
                isCharging = isCharging,
                isBypassActive = bypassActive,
                bypassToggleOn = bypassToggleOn,
                wiredChgCurrMicroAmps = wiredCurr,
                statusText = statusText,
            )
        }
    }

    override suspend fun setWiredCurrentLimit(microAmps: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            val safeValue = microAmps.coerceIn(0, 22_000_000)
            writeOneLine(OnyxSysfs.WIRED_CHG_CURR, safeValue.toString())
        }

    override suspend fun setBypassCharging(enabled: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            writeOneLine(OnyxSysfs.SMART_NIGHT, if (enabled) "1" else "0")
        }

    private fun readOneLine(path: String): String? = runCatching {
        val file = File(path)
        if (!file.canRead()) return null
        file.bufferedReader().use { it.readLine()?.trim() }
    }.getOrNull()

    private fun writeOneLine(path: String, value: String): Result<Unit> = runCatching {
        val file = File(path)
        if (!file.exists()) throw IOException("Missing node: $path")
        file.writeText("$value\n")
    }
}
