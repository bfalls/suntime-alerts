package com.bfalls.suntimealerts.tools.skybanner

import java.awt.FlowLayout
import java.awt.event.ActionEvent
import java.awt.event.KeyEvent
import java.math.BigDecimal
import javax.swing.AbstractAction
import javax.swing.JPanel
import javax.swing.JTextField
import javax.swing.KeyStroke

internal enum class CoordinateAxis(val label: String, private val limit: Double) {
    LATITUDE("Latitude", 90.0),
    LONGITUDE("Longitude", 180.0);

    fun read(text: String): Double {
        val value = text.trim().toDoubleOrNull()
        require(value != null && value in -limit..limit) { "$label must be between -$limit and $limit." }
        return value
    }

    fun step(value: Double, degrees: Long): String {
        val next = BigDecimal.valueOf(value) + BigDecimal.valueOf(degrees)
        val maximum = BigDecimal.valueOf(limit)
        val minimum = -maximum
        val adjusted = when {
            this == LATITUDE -> next.coerceIn(minimum, maximum)
            next > maximum -> next - (maximum - minimum)
            next < minimum -> next + (maximum - minimum)
            else -> next
        }
        return adjusted.stripTrailingZeros().toPlainString()
    }
}

internal fun buildCoordinateControls(field: JTextField, axis: CoordinateAxis, onChange: () -> Unit): JPanel {
    return JPanel(FlowLayout(FlowLayout.LEFT, 4, 0)).apply {
        field.accessibleContext.accessibleName = axis.label
        add(field)

        fun addStep(label: String, degrees: Long, keyCode: Int? = null) {
            fun step() {
                val value = runCatching { axis.read(field.text) }.getOrNull()
                if (value != null) field.text = axis.step(value, degrees)
                onChange()
            }
            add(repeatingButton(label, repeatMs = 125, action = ::step))
            if (keyCode != null) {
                field.inputMap.put(KeyStroke.getKeyStroke(keyCode, 0), label)
                field.actionMap.put(label, object : AbstractAction() {
                    override fun actionPerformed(event: ActionEvent) = step()
                })
            }
        }

        when (axis) {
            CoordinateAxis.LATITUDE -> {
                addStep("\u2191 North", 1, KeyEvent.VK_UP)
                addStep("\u2193 South", -1, KeyEvent.VK_DOWN)
            }
            CoordinateAxis.LONGITUDE -> {
                addStep("\u2190 West", -1)
                addStep("\u2192 East", 1)
            }
        }
    }
}
