package dev.doctorm4id.rot.systems.rotification

import dev.doctorm4id.m4id.message.M4idMsg
import kotlinx.serialization.Serializable
import kotlin.math.exp

@Serializable
data class RotificationMsg(val level: Float) : M4idMsg() {
	override fun onClientReceived() {
		RotificationClient.onLevel(level)
	}
}

object RotificationClient {
	private const val TAU_SECONDS = 1.2f

	private var target = 0f
	private var current = 0f
	private var lastNanos = 0L

	fun onLevel(level: Float) {
		target = (level / 75f).coerceIn(0f, 1.1f)
	}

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
