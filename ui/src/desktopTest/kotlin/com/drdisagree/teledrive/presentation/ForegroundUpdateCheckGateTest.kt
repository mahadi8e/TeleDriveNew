package com.drdisagree.teledrive.presentation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForegroundUpdateCheckGateTest {
    @Test
    fun `cold start always allows an immediate foreground check`() {
        assertTrue(ForegroundUpdateCheckGate { 0L }.tryBegin())
    }

    @Test
    fun `quick resume avoids duplicate requests but a later resume rechecks`() {
        var now = 0L
        val gate = ForegroundUpdateCheckGate { now }
        assertTrue(gate.tryBegin())
        now = 59L * 1_000_000_000L
        assertFalse(gate.tryBegin())
        now = 60L * 1_000_000_000L
        assertTrue(gate.tryBegin())
    }

    @Test
    fun `manual notification tap bypasses cooldown and refreshes the attempt time`() {
        var now = 0L
        val gate = ForegroundUpdateCheckGate { now }
        assertTrue(gate.tryBegin())
        now = 30L * 1_000_000_000L
        assertTrue(gate.tryBegin(force = true))
        now = 89L * 1_000_000_000L
        assertFalse(gate.tryBegin())
        now = 90L * 1_000_000_000L
        assertTrue(gate.tryBegin())
    }
}
