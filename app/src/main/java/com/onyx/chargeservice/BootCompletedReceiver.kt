package com.onyx.chargeservice

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.onyx.chargeservice.data.ChargingSpeed
import com.onyx.chargeservice.data.DirectSysfsBackend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val prefs = context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(MainActivity.KEY_SPEED) && !prefs.contains(MainActivity.KEY_CUSTOM_ENABLED)) {
            return
        }

        val microAmps = if (prefs.getBoolean(MainActivity.KEY_CUSTOM_ENABLED, false)) {
            (prefs.getFloat(MainActivity.KEY_CUSTOM_AMPS, ChargingSpeed.FAST.amps)
                .coerceIn(3.0f, 15.6f) * 1_000_000f).toInt()
        } else {
            runCatching {
                ChargingSpeed.valueOf(
                    prefs.getString(MainActivity.KEY_SPEED, ChargingSpeed.FAST.name)
                        ?: ChargingSpeed.FAST.name,
                )
            }.getOrDefault(ChargingSpeed.FAST).wiredCurrMicroAmps
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                DirectSysfsBackend().setWiredCurrentLimit(microAmps)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
