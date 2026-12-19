package com.bfalls.suntimealerts.alarm.presentation.ui

import com.bfalls.suntimealerts.alarm.domain.model.Coordinate
import com.bfalls.suntimealerts.alarm.domain.service.SkyInfoCalculator
import org.junit.Assert.*
import org.junit.Test
import java.time.ZonedDateTime

class SkyEventCountdownTest {
    private val coordinate = Coordinate(43.615, -116.2023)
    private val calculator = SkyInfoCalculator()
    private val noon = ZonedDateTime.parse("2026-10-04T12:00:00-06:00[America/Boise]")

    @Test fun formatsHoursAndMinutesAndUpdatesWithTheClock() {
        val sunset = calculator.calculate(noon, coordinate).today.sunset!!
        assertEquals("9 hrs 35 mins until sunset", text(sunset.minusHours(9).minusMinutes(35)))
        assertEquals("9 hrs 34 mins until sunset", text(sunset.minusHours(9).minusMinutes(34)))
        assertEquals("1 hr 1 min until sunset", text(sunset.minusHours(1).minusMinutes(1)))
    }

    @Test fun switchesAtBothEventBoundaries() {
        val day = calculator.calculate(noon, coordinate).today
        assertEquals("1 min until sunrise", text(day.sunrise!!.minusSeconds(1)))
        assertTrue(text(day.sunrise).endsWith("until sunset"))
        assertEquals("1 min until sunset", text(day.sunset!!.minusSeconds(1)))
        assertTrue(text(day.sunset).endsWith("until sunrise"))
    }

    @Test fun roundsUpWithoutZeroOrSixtyMinuteComponents() {
        val sunset = calculator.calculate(noon, coordinate).today.sunset!!
        assertEquals("1 hr until sunset", text(sunset.minusMinutes(59).minusSeconds(1)))
        assertEquals("1 min until sunset", text(sunset.minusNanos(1)))
    }

    @Test fun sunriseContinuesAcrossMidnightAndDstUsingElapsedTime() {
        val before = ZonedDateTime.parse("2026-11-01T00:30:00-06:00[America/Boise]")
        val metrics = calculator.calculate(before, coordinate)
        val sunrise = metrics.nextSunrise!!
        assertEquals("6 hrs 12 mins until sunrise", text(sunrise.minusHours(6).minusMinutes(12)))
        assertTrue(text(before.withHour(23).minusDays(1)).endsWith("until sunrise"))
    }

    @Test fun polarLocationsHaveAnExplicitFallback() {
        for (month in listOf(6, 12)) {
            val metrics = calculator.calculate(noon.withMonth(month).withDayOfMonth(21), Coordinate(85.0, 0.0))
            assertEquals("No sunrise or sunset nearby", SkyEventCountdown.text(metrics))
        }
    }

    private fun text(now: ZonedDateTime) = SkyEventCountdown.text(calculator.calculate(now, coordinate))
}
