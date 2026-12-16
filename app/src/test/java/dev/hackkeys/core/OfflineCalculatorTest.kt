package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineCalculatorTest {
    @Test fun precedenceAndParenthesesWork() {
        assertEquals("14", OfflineCalculator.evaluate("2 + 3 * 4"))
        assertEquals("20", OfflineCalculator.evaluate("(2 + 3) * 4"))
        assertEquals("-6", OfflineCalculator.evaluate("-2 * (1 + 2)"))
    }
    @Test fun decimalArithmeticAvoidsBinaryRounding() {
        assertEquals("0.3", OfflineCalculator.evaluate("0.1 + 0.2"))
        assertEquals("2", OfflineCalculator.evaluate("17 % 5"))
        assertEquals("0.125", OfflineCalculator.evaluate("1 / 8"))
    }
    @Test(expected = ArithmeticException::class)
    fun divisionByZeroFails() { OfflineCalculator.evaluate("1 / 0") }
    @Test(expected = IllegalArgumentException::class)
    fun codeIsNotExecutable() { OfflineCalculator.evaluate("System.exit(0)") }
    @Test(expected = IllegalArgumentException::class)
    fun trailingGarbageFails() { OfflineCalculator.evaluate("2 + 2 abc") }
    @Test(expected = IllegalArgumentException::class)
    fun missingParenthesisFails() { OfflineCalculator.evaluate("(2+2") }
    @Test(expected = IllegalArgumentException::class)
    fun deepNestingFailsSafely() { OfflineCalculator.evaluate("(".repeat(40) + "1" + ")".repeat(40)) }
}
