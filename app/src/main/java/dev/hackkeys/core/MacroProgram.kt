package dev.hackkeys.core

import java.util.Locale

/** Parses a macro without Android side effects; unknown syntax stays literal. */
object MacroProgram {
    sealed class Step {
        data class Text(val value: String) : Step()
        data class Key(val name: String, val modifiers: Set<String> = emptySet()) : Step()
        data class Wait(val ms: Int) : Step()
    }

    private val keys = setOf("ENTER", "TAB", "ESC", "BACKSPACE", "DEL", "LEFT", "RIGHT",
        "UP", "DOWN", "HOME", "END", "PGUP", "PGDN", "INS") + (1..12).map { "F$it" }
    private val modifiers = setOf("CTRL", "ALT", "SHIFT")

    fun parse(body: String): List<Step> {
        require(body.length <= 8000) { "Macro exceeds 8000 characters" }
        val output = ArrayList<Step>()
        val text = StringBuilder()
        fun flush() {
            if (text.isNotEmpty()) {
                output.add(Step.Text(text.toString()))
                text.setLength(0)
            }
        }
        var index = 0
        while (index < body.length) {
            if (body[index] == '{') {
                val end = body.indexOf('}', index + 1)
                if (end > index) {
                    val original = body.substring(index, end + 1)
                    val token = body.substring(index + 1, end).uppercase(Locale.ROOT)
                    val parts = token.split('+')
                    val mods = parts.dropLast(1)
                    val key = parts.last()
                    val wait = if (token.startsWith("WAIT:"))
                        token.removePrefix("WAIT:").toIntOrNull()?.takeIf { it in 1..30_000 } else null
                    when {
                        wait != null -> {
                            flush()
                            output.add(Step.Wait(wait))
                        }
                        token == "SPACE" -> text.append(' ')
                        token == "LBRACE" -> text.append('{')
                        token == "RBRACE" -> text.append('}')
                        key in keys && mods.all { it in modifiers } -> {
                            flush()
                            output.add(Step.Key(key, mods.toSet()))
                        }
                        mods.isNotEmpty() && mods.all { it in modifiers } &&
                            key.length == 1 && (key[0] in 'A'..'Z' || key[0] in '0'..'9' || key[0] in "/\\.,;'-=[]`") -> {
                            flush()
                            output.add(Step.Key(key, mods.toSet()))
                        }
                        else -> text.append(original)
                    }
                    index = end + 1
                    continue
                }
            }
            text.append(body[index++])
        }
        flush()
        return output
    }
}
