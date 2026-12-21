package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class MacroProgramTest {
    @Test fun punctuationAndDigitShortcutsAreExecutableSteps() {
        assertEquals(listOf(MacroProgram.Step.Key("/", setOf("CTRL")), MacroProgram.Step.Key("1", setOf("ALT"))),
            MacroProgram.parse("{CTRL+/}{ALT+1}"))
    }
    @Test fun textAndSpecialKeysPreserveOrder() {
        assertEquals(listOf(MacroProgram.Step.Text("git status"), MacroProgram.Step.Key("ENTER")),
            MacroProgram.parse("git status{ENTER}"))
    }

    @Test fun allModifiersCanApplyToNavigation() {
        assertEquals(listOf(MacroProgram.Step.Key("LEFT", setOf("CTRL", "SHIFT"))),
            MacroProgram.parse("{ctrl+shift+left}"))
    }

    @Test fun malformedTokensAreNeverSilentlyExecuted() {
        val text = "{CTRL+DELETEALL}{ALT+}{UNKNOWN}{CTRL+AB}{unclosed"
        assertEquals(listOf(MacroProgram.Step.Text(text)), MacroProgram.parse(text))
    }

    @Test fun spaceMergesIntoAdjacentText() {
        assertEquals(listOf(MacroProgram.Step.Text("hello world")), MacroProgram.parse("hello{SPACE}world"))
    }

    @Test fun letterShortcutsAreTypedSteps() {
        assertEquals(listOf(MacroProgram.Step.Key("C", setOf("CTRL", "ALT"))),
            MacroProgram.parse("{CTRL+ALT+C}"))
    }

    @Test fun functionKeysAndInsertSupportModifiers() {
        assertEquals(listOf(MacroProgram.Step.Key("F12", setOf("CTRL", "SHIFT")),
            MacroProgram.Step.Key("INS"), MacroProgram.Step.Text("{F13}")),
            MacroProgram.parse("{CTRL+SHIFT+F12}{INS}{F13}"))
    }

    @Test fun literalBracesCannotBecomeExecutableTokens() {
        assertEquals(listOf(MacroProgram.Step.Text("{ENTER}")),
            MacroProgram.parse("{LBRACE}ENTER{RBRACE}"))
    }

    @Test fun waitTokenIsBoundedAndMalformedWaitStaysLiteral() {
        assertEquals(listOf(MacroProgram.Step.Text("a"), MacroProgram.Step.Wait(250), MacroProgram.Step.Text("b")),
            MacroProgram.parse("a{WAIT:250}b"))
        assertEquals(listOf(MacroProgram.Step.Text("{WAIT:0}{WAIT:99999}{WAIT:x}")),
            MacroProgram.parse("{WAIT:0}{WAIT:99999}{WAIT:x}"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun oversizedProgramsAreRejected() { MacroProgram.parse("x".repeat(8001)) }
}
