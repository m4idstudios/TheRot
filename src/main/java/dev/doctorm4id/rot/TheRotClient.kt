package dev.doctorm4id.rot

import kotlin.math.exp

object TheRotClient {
    private const val TAU_SECONDS = 0.8f

    private var target = 0f
    private var current = 0f
    private var lastNanos = 0L

    fun setTarget(strength: Float) { target = strength.coerceIn(0f, 1f) }

    fun strength(): Float {
        val now = System.nanoTime()
        val dt = if (lastNanos == 0L) 0f else ((now - lastNanos) / 1_000_000_000.0).toFloat().coerceAtMost(0.25f)
        lastNanos = now
        current += (target - current) * (1f - exp((-dt / TAU_SECONDS).toDouble()).toFloat())
        if (current < 0.001f && target == 0f) current = 0f
        return current
    }

    fun reset() { target = 0f; current = 0f; lastNanos = 0L }
}