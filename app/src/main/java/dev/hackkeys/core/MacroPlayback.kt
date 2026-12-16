package dev.hackkeys.core

/** Cooperative playback: cancellation and editor rejection stop all subsequent steps. */
class MacroPlayback(
    private val schedule: (() -> Unit) -> Unit,
    private val apply: (MacroProgram.Step) -> Boolean,
    private val completed: (Boolean) -> Unit,
) {
    private var generation = 0L
    var running = false
        private set

    fun cancel() { generation++; running = false }

    fun start(steps: List<MacroProgram.Step>) {
        cancel()
        val token = generation
        val program = steps.toList()
        running = true
        fun next(index: Int) {
            if (!running || generation != token) return
            if (index == program.size) {
                running = false
                completed(true)
                return
            }
            val accepted = runCatching { apply(program[index]) }.getOrDefault(false)
            if (generation != token || !running) return
            if (!accepted) {
                running = false
                completed(false)
            } else schedule { next(index + 1) }
        }
        schedule { next(0) }
    }
}
