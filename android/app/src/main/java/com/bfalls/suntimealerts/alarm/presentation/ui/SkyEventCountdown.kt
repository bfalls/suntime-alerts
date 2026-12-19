package com.bfalls.suntimealerts.alarm.presentation.ui

import com.bfalls.suntimealerts.alarm.domain.service.SkyInfoMetrics
import java.time.Duration

internal object SkyEventCountdown {
    fun text(metrics: SkyInfoMetrics): String {
        val event = listOfNotNull(
            metrics.nextSunrise?.let { it to "sunrise" },
            metrics.nextSunset?.let { it to "sunset" }
        ).filter { it.first.isAfter(metrics.now) }.minByOrNull { it.first.toInstant() }
            ?: return "No sunrise or sunset nearby"
        val remaining = Duration.between(metrics.now, event.first)
        val minutes = (remaining.toMinutes() + if (remaining.seconds % 60 != 0L || remaining.nano != 0) 1 else 0).coerceAtLeast(1)
        val hours = minutes / 60
        val mins = minutes % 60
        val duration = buildList {
            if (hours > 0) add("$hours ${if (hours == 1L) "hr" else "hrs"}")
            if (mins > 0) add("$mins ${if (mins == 1L) "min" else "mins"}")
        }.joinToString(" ")
        return "$duration until ${event.second}"
    }
}
