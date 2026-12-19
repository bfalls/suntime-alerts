package com.bfalls.suntimealerts.tools.skybanner

import com.bfalls.suntimealerts.alarm.domain.model.Coordinate
import java.awt.event.ActionEvent
import java.awt.event.KeyEvent
import java.time.ZonedDateTime
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.swing.JButton
import javax.swing.JTextField
import javax.swing.KeyStroke
import javax.swing.SwingUtilities
import javax.swing.Timer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CoordinateControlsTest {
    @Test
    fun `latitude keys update the preview immediately and stop at the poles`() {
        SwingUtilities.invokeAndWait {
            val field = JTextField("43.6121")
            val preview = SkyBannerPanel()
            val now = ZonedDateTime.parse("2026-12-18T19:00:00Z")
            fun refresh() {
                val latitude = CoordinateAxis.LATITUDE.read(field.text)
                preview.state = PreviewState(now, Coordinate(latitude, -116.3915))
            }
            buildCoordinateControls(field, CoordinateAxis.LATITUDE, ::refresh)
            refresh()
            val originalPosition = preview.metrics!!.sunPosition

            pressKey(field, KeyEvent.VK_UP)
            assertEquals("44.6121", field.text)
            assertEquals(44.6121, preview.metrics!!.coordinate.latitude)
            assertNotEquals(originalPosition, preview.metrics!!.sunPosition)
            pressKey(field, KeyEvent.VK_DOWN)
            assertEquals("43.6121", field.text)
            field.text = "89.5"
            pressKey(field, KeyEvent.VK_UP)
            assertEquals(90.0, preview.metrics!!.coordinate.latitude)
            field.text = "-89.5"
            pressKey(field, KeyEvent.VK_DOWN)
            assertEquals(-90.0, preview.metrics!!.coordinate.latitude)
        }
    }

    @Test
    fun `longitude buttons update the preview across the 180 degree meridian`() {
        SwingUtilities.invokeAndWait {
            val field = JTextField("179.5")
            val preview = SkyBannerPanel()
            val now = ZonedDateTime.parse("2026-12-18T19:00:00Z")
            val controls = buildCoordinateControls(field, CoordinateAxis.LONGITUDE) {
                val longitude = CoordinateAxis.LONGITUDE.read(field.text)
                preview.state = PreviewState(now, Coordinate(43.6121, longitude))
            }
            val (west, east) = controls.components.filterIsInstance<JButton>()

            east.doClick(0)
            assertEquals("-179.5", field.text)
            assertEquals(-179.5, preview.metrics!!.coordinate.longitude)
            val eastPosition = preview.metrics!!.moonPosition
            west.doClick(0)
            assertEquals("179.5", field.text)
            assertEquals(179.5, preview.metrics!!.coordinate.longitude)
            assertNotEquals(eastPosition, preview.metrics!!.moonPosition)
        }
    }

    @Test
    fun `a held direction button moves immediately and repeats until released`() {
        val steps = CountDownLatch(3)
        lateinit var field: JTextField
        lateinit var north: JButton
        lateinit var firstValue: String
        SwingUtilities.invokeAndWait {
            field = JTextField("0")
            val controls = buildCoordinateControls(field, CoordinateAxis.LATITUDE) { steps.countDown() }
            north = controls.components.filterIsInstance<JButton>().first()
            north.model.isArmed = true
            north.model.isPressed = true
            firstValue = field.text
        }

        val afterRelease = CountDownLatch(1)
        lateinit var releasedValue: String
        try {
            assertEquals("1", firstValue)
            assertTrue(steps.await(3, TimeUnit.SECONDS))
        } finally {
            SwingUtilities.invokeAndWait {
                val beforeRelease = field.text
                north.model.isPressed = false
                north.model.isArmed = false
                releasedValue = field.text
                assertEquals(beforeRelease, releasedValue)
                Timer(350) { afterRelease.countDown() }.apply {
                    isRepeats = false
                    start()
                }
            }
        }
        assertTrue(afterRelease.await(3, TimeUnit.SECONDS))
        SwingUtilities.invokeAndWait { assertEquals(releasedValue, field.text) }
    }

    private fun pressKey(field: JTextField, keyCode: Int) {
        val actionKey = field.inputMap.get(KeyStroke.getKeyStroke(keyCode, 0))
        field.actionMap.get(actionKey).actionPerformed(ActionEvent(field, ActionEvent.ACTION_PERFORMED, null))
    }
}
