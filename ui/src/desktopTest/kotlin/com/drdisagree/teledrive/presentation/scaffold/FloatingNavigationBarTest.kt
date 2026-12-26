package com.drdisagree.teledrive.presentation.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.presentation.DpRect
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class FloatingNavigationBarTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun barUsesAvailableWidthAtDifferentPhoneSizesAndSelections() {
        var width by mutableStateOf(320.dp)
        var selected by mutableIntStateOf(0)
        var slots by mutableStateOf(emptyMap<Int, DpRect>())
        rule.setContent {
            Box(Modifier.width(width)) {
                FloatingNavigationBar(null, selected, {}, slots) { index, rect ->
                    if (slots[index] != rect) slots = slots + (index to rect)
                }
            }
        }
        fun assertSpans(expected: Float) {
            rule.waitUntil(5000) { slots.size == 4 }
            rule.runOnIdle {
                val left = slots.values.minOf { it.left.value }
                val right = slots.values.maxOf { (it.left + it.width).value }
                assertTrue(abs(left) < 2f)
                assertTrue("inner bar width was ${right-left}", abs(right - left - expected) < 3f)
            }
        }
        // Container has 12dp external and 10dp internal padding on each side.
        assertSpans(276f)
        rule.runOnIdle { selected = 3 }
        rule.waitForIdle()
        assertSpans(276f)
        rule.runOnIdle { width = 400.dp }
        rule.waitForIdle()
        assertSpans(356f)
    }
}
