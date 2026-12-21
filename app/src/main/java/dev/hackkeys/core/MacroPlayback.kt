package dev.hackkeys.core

/** Cooperative playback: cancellation and editor rejection stop all subsequent steps. */
class MacroPlayback(
    private val schedule: (Long, () -> Unit) -> Unit,
    private val apply: (MacroProgram.Step) -> Boolean,
    private val completed: (Boolean) -> Unit,
    private val stepDelay: () -> Long = { 16L },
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
            val step = program[index]
            if (step is MacroProgram.Step.Wait) {
                schedule(step.ms.toLong()) { next(index + 1) }
                return
            }
            val accepted = runCatching { apply(step) }.getOrDefault(false)
            if (generation != token || !running) return
            if (!accepted) {
                running = false
                completed(false)
            } else schedule(stepDelay().coerceIn(0L, 500L)) { next(index + 1) }
        }
        schedule(0L) { next(0) }
    }
}
