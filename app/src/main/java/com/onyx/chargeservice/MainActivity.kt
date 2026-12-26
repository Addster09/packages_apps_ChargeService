package com.onyx.chargeservice

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.onyx.chargeservice.data.BatteryTelemetry
import com.onyx.chargeservice.data.ChargingSpeed
import com.onyx.chargeservice.data.DirectSysfsBackend
import com.onyx.chargeservice.ui.ChargeServiceScreen
import com.onyx.chargeservice.ui.ChargeServiceTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedSpeed = runCatching {
            ChargingSpeed.valueOf(prefs.getString(KEY_SPEED, ChargingSpeed.FAST.name) ?: ChargingSpeed.FAST.name)
        }.getOrDefault(ChargingSpeed.FAST)
        val savedCustomEnabled = prefs.getBoolean(KEY_CUSTOM_ENABLED, false)
        val savedCustomAmps = prefs.getFloat(KEY_CUSTOM_AMPS, ChargingSpeed.FAST.amps).coerceIn(3.0f, 15.6f)

        setContent {
            ChargeServiceTheme {
                val scope = rememberCoroutineScope()
                val backend = remember { DirectSysfsBackend() }

                var telemetry by remember { mutableStateOf(BatteryTelemetry()) }
                var selectedSpeed by remember { mutableStateOf(savedSpeed) }
                var customEnabled by remember { mutableStateOf(savedCustomEnabled) }
                var customAmps by remember { mutableFloatStateOf(savedCustomAmps) }
                var errorMessage by remember { mutableStateOf<String?>(null) }

                suspend fun refresh() {
                    backend.readTelemetry()
                        .onSuccess {
                            telemetry = it
                            errorMessage = null
                        }
                        .onFailure {
                            errorMessage = it.message ?: "Failed to read battery status"
                        }
                }

                LaunchedEffect(Unit) {
                    while (true) {
                        refresh()
                        delay(2000)
                    }
                }

                fun writeLimit(microAmps: Int) {
                    scope.launch {
                        backend.setWiredCurrentLimit(microAmps)
                            .onSuccess {
                                errorMessage = null
                                refresh()
                            }
                            .onFailure {
                                errorMessage = it.message ?: "Failed to set wired_chg_curr"
                            }
                    }
                }

                ChargeServiceScreen(
                    telemetry = telemetry,
                    selectedSpeed = selectedSpeed,
                    customEnabled = customEnabled,
                    customAmps = customAmps,
                    errorMessage = errorMessage,
                    onBackClick = { finish() },
                    onSelectSpeed = { speed ->
                        customEnabled = false
                        selectedSpeed = speed
                        prefs.edit()
                            .putBoolean(KEY_CUSTOM_ENABLED, false)
                            .putString(KEY_SPEED, speed.name)
                            .apply()
                        writeLimit(speed.wiredCurrMicroAmps)
                    },
                    onToggleCustom = { enabled ->
                        customEnabled = enabled
                        prefs.edit()
                            .putBoolean(KEY_CUSTOM_ENABLED, enabled)
                            .apply()
                        if (enabled) {
                            writeLimit((customAmps * 1_000_000f).toInt())
                        } else {
                            writeLimit(selectedSpeed.wiredCurrMicroAmps)
                        }
                    },
                    onCustomAmpsChange = { amps ->
                        customAmps = amps
                    },
                    onCustomAmpsCommit = {
                        prefs.edit()
                            .putFloat(KEY_CUSTOM_AMPS, customAmps)
                            .apply()
                        if (customEnabled) {
                            writeLimit((customAmps * 1_000_000f).toInt())
                        }
                    },
                    onToggleBypass = { enabled ->
                        scope.launch {
                            backend.setBypassCharging(enabled)
                                .onSuccess {
                                    errorMessage = null
                                    refresh()
                                }
                                .onFailure {
                                    errorMessage = it.message ?: "Failed to toggle smart_night"
                                }
                        }
                    },
                )
            }
        }
    }

    internal companion object {
        const val PREFS_NAME = "charge_service"
        const val KEY_SPEED = "selected_speed"
        const val KEY_CUSTOM_ENABLED = "custom_enabled"
        const val KEY_CUSTOM_AMPS = "custom_amps"
    }
}
