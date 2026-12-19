package com.bfalls.suntimealerts.alarm.presentation.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bfalls.suntimealerts.alarm.domain.model.Coordinate
import com.bfalls.suntimealerts.alarm.domain.service.SkyInfoCalculator
import com.bfalls.suntimealerts.ui.theme.SuntimeAlertsTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.ZonedDateTime

@RunWith(AndroidJUnit4::class)
class SkyEventStripTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val metrics = SkyInfoCalculator().calculate(
        ZonedDateTime.parse("2026-10-04T12:00:00-06:00[America/Boise]"), Coordinate(43.615, -116.2023)
    )

    @Test fun narrowScreenStacksDetailsAndOpensCurrentMetrics() {
        var opened = false
        show(320, onOpen = { opened = true })
        assertStacked()
        rule.onNodeWithTag("sky_details_button").assertIsDisplayed().performClick()
        rule.runOnIdle { assertTrue(opened) }
        rule.onNodeWithTag("sky_event_countdown").assertTextEquals(SkyEventCountdown.text(metrics))
    }

    @Test fun wideScreenFitsBothItemsWithoutOverlap() {
        show(600)
        val countdown = rule.onNodeWithTag("sky_event_countdown").getUnclippedBoundsInRoot()
        val button = rule.onNodeWithTag("sky_details_button").getUnclippedBoundsInRoot()
        assertTrue(button.left >= countdown.right)
        assertTrue(button.top < countdown.bottom && button.bottom > countdown.top)
    }

    @Test fun largeTextStacksDetailsEvenOnAWiderScreen() {
        show(600, fontScale = 2f)
        assertStacked()
    }

    private fun assertStacked() {
        val countdown = rule.onNodeWithTag("sky_event_countdown").getUnclippedBoundsInRoot()
        val button = rule.onNodeWithTag("sky_details_button").getUnclippedBoundsInRoot()
        assertTrue(button.top >= countdown.bottom)
    }

    private fun show(width: Int, fontScale: Float = 1f, onOpen: () -> Unit = {}) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                SuntimeAlertsTheme {
                    Box(Modifier.requiredWidth(width.dp)) {
                        SkyEventStrip(metrics) { assertEquals(metrics, it); onOpen() }
                    }
                }
            }
        }
    }
}
