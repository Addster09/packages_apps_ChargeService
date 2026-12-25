package com.onyx.chargeservice.data

interface ChargingBackend {
    suspend fun readTelemetry(): Result<BatteryTelemetry>
    suspend fun setWiredCurrentLimit(microAmps: Int): Result<Unit>
    suspend fun setBypassCharging(enabled: Boolean): Result<Unit>
}
