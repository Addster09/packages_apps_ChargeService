package com.onyx.chargeservice

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.onyx.chargeservice.data.DirectSysfsBackend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class BypassTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val backend = DirectSysfsBackend()

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val isArmedOrActive = qsTile?.state == Tile.STATE_ACTIVE || qsTile?.subtitle == "Standby"
        val targetEnabled = !isArmedOrActive
        scope.launch {
            backend.setBypassCharging(targetEnabled)
                .onSuccess { refreshTile() }
                .onFailure { updateTile(active = false, subtitle = "Unavailable", unavailable = true) }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun refreshTile() {
        scope.launch {
            backend.readTelemetry()
                .onSuccess { telemetry ->
                    val subtitle = when {
                        telemetry.isBypassActive -> "Active"
                        telemetry.bypassToggleOn -> "Standby"
                        else -> "Off"
                    }
                    updateTile(
                        active = telemetry.isBypassActive,
                        subtitle = subtitle,
                        unavailable = false,
                    )
                }
                .onFailure {
                    updateTile(active = false, subtitle = "Unavailable", unavailable = true)
                }
        }
    }

    private fun updateTile(
        enabled: Boolean = false,
        active: Boolean = enabled,
        subtitle: String = if (active) "Active" else "Off",
        unavailable: Boolean,
    ) {
        val tile = qsTile ?: return
        tile.label = "Bypass charging"
        when {
            unavailable -> {
                tile.state = Tile.STATE_UNAVAILABLE
                tile.subtitle = "Unavailable"
            }
            active -> {
                tile.state = Tile.STATE_ACTIVE
                tile.subtitle = subtitle
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                tile.subtitle = subtitle
            }
        }
        tile.updateTile()
    }
}
