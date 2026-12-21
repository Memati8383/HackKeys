package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test
import java.util.ArrayDeque

class MacroPlaybackTest {
    private val queue = ArrayDeque<() -> Unit>()
    private val delays = ArrayDeque<Long>()
    private val applied = mutableListOf<MacroProgram.Step>()
    private val results = mutableListOf<Boolean>()
    private fun drain() { while (queue.isNotEmpty()) queue.removeFirst().invoke() }
    private fun runner(accept: (MacroProgram.Step) -> Boolean = { true }) = MacroPlayback(
        { delay, block -> delays.addLast(delay); queue.addLast(block) },
        { applied.add(it); accept(it) }, { results.add(it) })

    @Test fun stepsYieldAndPreserveOrder() {
        val runner = runner()
        val program = MacroProgram.parse("one{ENTER}two")
        runner.start(program)
        assertTrue(applied.isEmpty())
        queue.removeFirst().invoke()
        assertEquals(program.take(1), applied)
        assertTrue(runner.running)
        drain()
        assertEquals(program, applied)
        assertEquals(listOf(true), results)
        assertFalse(runner.running)
    }

    @Test fun rejectionStopsWithoutApplyingRemainingSteps() {
        val runner = runner { false }
        runner.start(MacroProgram.parse("one{ENTER}two"))
        drain()
        assertEquals(1, applied.size)
        assertEquals(listOf(false), results)
    }

    @Test fun exceptionsStopPlayback() {
        runner { error("editor gone") }.start(MacroProgram.parse("one{ENTER}"))
        drain()
        assertEquals(listOf(false), results)
    }

    @Test fun cancellationRejectsAlreadyQueuedCallbacks() {
        val runner = runner()
        runner.start(MacroProgram.parse("one{ENTER}two"))
        queue.removeFirst().invoke()
        runner.cancel()
        drain()
        assertEquals(1, applied.size)
        assertTrue(results.isEmpty())
    }

    @Test fun replacementDoesNotExecuteOldProgram() {
        val runner = runner()
        runner.start(MacroProgram.parse("old{ENTER}"))
        runner.start(MacroProgram.parse("new"))
        drain()
        assertEquals(listOf(MacroProgram.Step.Text("new")), applied)
        assertEquals(listOf(true), results)
    }

    @Test fun cancellationDuringApplyDoesNotReportSuccess() {
        lateinit var runner: MacroPlayback
        runner = runner { runner.cancel(); true }
        runner.start(MacroProgram.parse("one{ENTER}"))
        drain()
        assertEquals(1, applied.size)
        assertTrue(results.isEmpty())
    }

    @Test fun emptyProgramCompletesWithoutEditorCalls() {
        val runner = runner()
        runner.start(emptyList())
        drain()
        assertTrue(applied.isEmpty())
        assertEquals(listOf(true), results)
        assertFalse(runner.running)
    }

    @Test fun newPlaybackCanStartAfterRejection() {
        var accept = false
        val runner = runner { accept }
        runner.start(MacroProgram.parse("old{ENTER}"))
        drain()
        accept = true
        runner.start(MacroProgram.parse("new"))
        drain()
        assertEquals(listOf(false, true), results)
        assertEquals(listOf(MacroProgram.Step.Text("old"), MacroProgram.Step.Text("new")), applied)
    }

    @Test fun waitStepSchedulesItsOwnDelayWithoutEditorCall() {
        val runner = runner()
        val program = MacroProgram.parse("a{WAIT:500}b")
        runner.start(program)
        drain()
        assertEquals(listOf(MacroProgram.Step.Text("a"), MacroProgram.Step.Text("b")), applied)
        assertTrue(500L in delays)
        assertEquals(listOf(true), results)
    }
}
