package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class SessionGateTest {
    @Test fun replacedSessionCannotDeliverIntoNewEditor() {
        val gate = SessionGate()
        val old = gate.start()
        gate.cancel()
        val current = gate.start()
        assertFalse(gate.accepts(old))
        assertFalse(gate.finish(old))
        assertTrue(gate.accepts(current))
    }

    @Test fun finalResultCanBeConsumedOnlyOnce() {
        val gate = SessionGate()
        val token = gate.start()
        assertTrue(gate.finish(token))
        assertFalse(gate.finish(token))
        assertFalse(gate.accepts(token))
    }
}
