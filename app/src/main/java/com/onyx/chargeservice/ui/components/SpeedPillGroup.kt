package com.onyx.chargeservice.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onyx.chargeservice.R
import com.onyx.chargeservice.data.ChargingSpeed
import com.onyx.chargeservice.data.estimateMinutesToFull
import com.onyx.chargeservice.data.formatEta
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun SpeedPillGroup(
    selectedSpeed: ChargingSpeed,
    customEnabled: Boolean,
    showEta: Boolean,
    percent: Int,
    chargeFullMah: Int,
    onSelectSpeed: (ChargingSpeed) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val speeds = ChargingSpeed.entries
    val bouncySpring = spring<Float>(
        dampingRatio = 0.36f,
        stiffness = Spring.StiffnessMediumLow,
    )
    val dpSpring = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
        visibilityThreshold = 0.1.dp,
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (customEnabled) 0.5f else 1f),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        speeds.forEachIndexed { index, speed ->
            val isSelected = !customEnabled && speed == selectedSpeed
            var tapCount by remember { mutableIntStateOf(0) }

            val innerCorner by animateDpAsState(
                targetValue = if (isSelected) 28.dp else 10.dp,
                animationSpec = dpSpring,
                label = "innerCorner",
            )
            val startCorner = if (index == 0) 28.dp else innerCorner
            val endCorner = if (index == speeds.lastIndex) 28.dp else innerCorner
            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner,
            )

            val bg by animateColorAsState(
                targetValue = if (isSelected) cs.primary else cs.surfaceContainerHigh,
                animationSpec = tween(180),
                label = "pillBg",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) cs.onPrimary else cs.onSurface,
                animationSpec = tween(180),
                label = "pillFg",
            )
            val subFg by animateColorAsState(
                targetValue = if (isSelected) cs.onPrimary.copy(alpha = 0.78f) else cs.onSurfaceVariant,
                animationSpec = tween(180),
                label = "pillSubFg",
            )

            val tileScale = remember { Animatable(1f) }
            val iconScale = remember { Animatable(1f) }
            val iconJump = remember { Animatable(0f) }

            LaunchedEffect(isSelected, tapCount) {
                if (isSelected) {
                    launch {
                        tileScale.snapTo(0.88f)
                        tileScale.animateTo(1f, bouncySpring)
                    }
                    launch {
                        iconScale.snapTo(0.58f)
                        iconScale.animateTo(1f, bouncySpring)
                    }
                    launch {
                        iconJump.snapTo(-10f)
                        iconJump.animateTo(0f, bouncySpring)
                    }
                } else {
                    tileScale.animateTo(1f, tween(120))
                    iconScale.animateTo(1f, tween(120))
                    iconJump.animateTo(0f, tween(120))
                }
            }

            val iconRes = when (speed) {
                ChargingSpeed.SLOW -> R.drawable.ic_speed_slow
                ChargingSpeed.FAST -> R.drawable.ic_speed_fast
                ChargingSpeed.TURBO -> R.drawable.ic_speed_superfast
            }

            val subLabel = if (showEta) {
                formatEta(estimateMinutesToFull(percent, chargeFullMah, speed.amps))
            } else {
                String.format(Locale.US, "%.1f A", speed.amps)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = tileScale.value
                        scaleY = tileScale.value
                    }
                    .clip(shape)
                    .background(bg)
                    .clickable {
                        tapCount++
                        onSelectSpeed(speed)
                    }
                    .padding(vertical = 9.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = speed.label,
                        tint = fg,
                        modifier = Modifier
                            .size(17.dp)
                            .graphicsLayer {
                                scaleX = iconScale.value
                                scaleY = iconScale.value
                                translationY = iconJump.value
                            },
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = speed.label,
                        color = fg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = subLabel,
                        color = subFg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
