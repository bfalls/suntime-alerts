package com.bfalls.suntimealerts.alarm.presentation.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.bfalls.suntimealerts.alarm.domain.service.SkyBackgroundModel
import com.bfalls.suntimealerts.alarm.domain.service.SkyInfoMetrics

/** Shares the sky's altitude-based palette and updates with the same live metrics. */
@Composable
internal fun SkyEventStrip(metrics: SkyInfoMetrics, onOpenDetails: ((SkyInfoMetrics) -> Unit)?) {
    val sky = SkyBackgroundModel.compute(
        metrics.sunPosition.altitudeDeg,
        metrics.today.sunrise != null && metrics.today.sunset != null
    )
    // Use the sky gradient's upper color for a calm, even strip with reliable contrast.
    val background by animateColorAsState(Color(sky.gradientStops.first().color), tween(1000), label = "Countdown sky color")
    val foreground = if (background.luminance() > 0.179f) Color.Black else Color.White
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(background)
            .testTag("sky_event_strip")
    ) {
        val inline = maxWidth / LocalDensity.current.fontScale >= 440.dp
        val countdown: @Composable () -> Unit = {
            Text(
                SkyEventCountdown.text(metrics), color = foreground,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).testTag("sky_event_countdown")
            )
        }
        val details: @Composable () -> Unit = {
            if (onOpenDetails != null) {
                TextButton(
                    onClick = { onOpenDetails(metrics) },
                    colors = ButtonDefaults.textButtonColors(contentColor = foreground),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("sky_details_button")
                ) {
                    Text("Sun & Moon details", style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
        if (inline) {
            Row(Modifier.fillMaxWidth().padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                countdown()
                details()
            }
        } else {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                countdown()
                details()
            }
        }
    }
}
