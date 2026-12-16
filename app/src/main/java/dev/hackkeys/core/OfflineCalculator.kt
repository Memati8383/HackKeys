package dev.hackkeys.core

import java.math.BigDecimal
import java.math.MathContext

/** Small arithmetic grammar; no script engine, variables, reflection or I/O. */
object OfflineCalculator {
    fun evaluate(expression: String): String {
        require(expression.length <= 1024) { "Expression too long" }
        val parser = Parser(expression)
        val result = parser.expression(0)
        parser.space()
        require(parser.atEnd()) { "Unexpected input" }
        return result.stripTrailingZeros().toPlainString()
    }

    private class Parser(private val source: String) {
        private var position = 0
        private val context = MathContext.DECIMAL128
        fun atEnd() = position == source.length
        fun space() { while (!atEnd() && source[position].isWhitespace()) position++ }
        private fun take(c: Char): Boolean {
            space()
            if (atEnd() || source[position] != c) return false
            position++
            return true
        }
        fun expression(depth: Int): BigDecimal {
            var value = term(depth)
            while (true) value = when {
                take('+') -> value.add(term(depth), context)
                take('-') -> value.subtract(term(depth), context)
                else -> return value
            }
        }
        private fun term(depth: Int): BigDecimal {
            var value = factor(depth)
            while (true) value = when {
                take('*') -> value.multiply(factor(depth), context)
                take('/') -> value.divide(factor(depth), context)
                take('%') -> value.remainder(factor(depth), context)
                else -> return value
            }
        }
        private fun factor(depth: Int): BigDecimal {
            require(depth <= 32) { "Expression nested too deeply" }
            if (take('+')) return factor(depth + 1)
            if (take('-')) return factor(depth + 1).negate(context)
            if (take('(')) {
                val value = expression(depth + 1)
                require(take(')')) { "Missing closing parenthesis" }
                return value
            }
            space()
            val start = position
            while (!atEnd() && (source[position] in '0'..'9' || source[position] == '.')) position++
            require(position > start && position - start <= 128) { "Invalid number" }
            return source.substring(start, position).toBigDecimal(context)
        }
    }
}
