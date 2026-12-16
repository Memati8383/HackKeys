package dev.hackkeys.core

/** Rejects late callbacks from a cancelled or replaced asynchronous session. */
class SessionGate {
    private var generation = 0L
    private var active = false

    fun start(): Long { generation++; active = true; return generation }
    fun accepts(token: Long): Boolean = active && token == generation
    fun cancel() { generation++; active = false }
    fun finish(token: Long): Boolean {
        if (!accepts(token)) return false
        active = false
        return true
    }
}
