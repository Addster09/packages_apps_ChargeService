package com.onyx.chargeservice.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onyx.chargeservice.R
import com.onyx.chargeservice.data.BatteryTelemetry
import com.onyx.chargeservice.data.ChargingSpeed
import com.onyx.chargeservice.data.estimateMinutesToFull
import com.onyx.chargeservice.data.formatEta
import com.onyx.chargeservice.ui.components.BatteryHeroCard
import com.onyx.chargeservice.ui.components.DottedSlider
import com.onyx.chargeservice.ui.components.SpeedPillGroup
import java.util.Locale

@Composable
fun ChargeServiceScreen(
    telemetry: BatteryTelemetry,
    selectedSpeed: ChargingSpeed,
    customEnabled: Boolean,
    customAmps: Float,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onSelectSpeed: (ChargingSpeed) -> Unit,
    onToggleCustom: (Boolean) -> Unit,
    onCustomAmpsChange: (Float) -> Unit,
    onCustomAmpsCommit: () -> Unit,
    onToggleBypass: (Boolean) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val activeAmps = if (customEnabled) customAmps else selectedSpeed.amps
    val showEta = telemetry.isCharging && !telemetry.isBypassActive
    val activeEta = estimateMinutesToFull(telemetry.percent, telemetry.chargeFullMah, activeAmps)
    val heroEtaText: String? = when {
        telemetry.isBypassActive -> null
        !telemetry.isCharging -> null
        telemetry.percent >= 100 -> "Fully charged"
        else -> "${formatEta(activeEta)} to full"
    }

    val bypassBg by animateColorAsState(
        targetValue = if (telemetry.isBypassActive) cs.primaryContainer else cs.surfaceContainer,
        animationSpec = tween(200),
        label = "bypassBg",
    )
    val bypassTitleColor by animateColorAsState(
        targetValue = if (telemetry.isBypassActive) cs.onPrimaryContainer else cs.onSurface,
        animationSpec = tween(200),
        label = "bypassTitle",
    )
    val bypassSubColor by animateColorAsState(
        targetValue = if (telemetry.isBypassActive) {
            cs.onPrimaryContainer.copy(alpha = 0.8f)
        } else {
            cs.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "bypassSub",
    )
    val bypassSubtitle = when {
        telemetry.isBypassActive -> "Bypass charging active"
        telemetry.bypassToggleOn -> "Standby"
        else -> "Off"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(cs.surfaceContainer)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = cs.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        Text(
            text = "Addster Charging Service",
            color = cs.onBackground,
            fontSize = 34.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(start = 2.dp),
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = cs.onErrorContainer,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cs.errorContainer)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        BatteryHeroCard(
            telemetry = telemetry,
            etaText = heroEtaText,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Charging speed",
            color = cs.onSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 6.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        SpeedPillGroup(
            selectedSpeed = selectedSpeed,
            customEnabled = customEnabled,
            showEta = showEta,
            percent = telemetry.percent,
            chargeFullMah = telemetry.chargeFullMah,
            onSelectSpeed = onSelectSpeed,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cs.surfaceContainer)
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Custom charging speed",
                    color = cs.onSurface,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = customEnabled,
                    onCheckedChange = onToggleCustom,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(modifier = Modifier.alpha(if (customEnabled) 1f else 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f A", customAmps),
                        color = if (customEnabled) cs.primary else cs.onSurface,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Normal,
                    )
                    Text(
                        text = when {
                            customEnabled && showEta -> "${formatEta(activeEta)} to full"
                            customEnabled -> "Active"
                            else -> "Off"
                        },
                        color = cs.onSurfaceVariant,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                DottedSlider(
                    value = customAmps,
                    minValue = 3.0f,
                    maxValue = 15.6f,
                    step = 0.2f,
                    enabled = customEnabled,
                    onValueChange = onCustomAmpsChange,
                    onValueChangeFinished = onCustomAmpsCommit,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("3.0 A", color = cs.onSurfaceVariant, fontSize = 12.sp)
                    Text("15.6 A", color = cs.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Bypass charging",
            color = cs.onSurfaceVariant,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 6.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(bypassBg)
                .clickable { onToggleBypass(!telemetry.bypassToggleOn) }
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bypass charging",
                    color = bypassTitleColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = bypassSubtitle,
                    color = bypassSubColor,
                    fontSize = 13.sp,
                    minLines = 1,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = telemetry.bypassToggleOn,
                onCheckedChange = onToggleBypass,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
