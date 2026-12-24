package dev.doctorm4id.rot.systems.rotification

import dev.doctorm4id.m4id.message.M4idMsg
import kotlinx.serialization.Serializable
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap
import net.minecraft.core.BlockPos
import kotlin.math.floor

@Serializable
class RotificationCellsMsg(val baseX: Int, val baseY: Int, val baseZ: Int, val offsets: IntArray, val milli: IntArray) : M4idMsg() {
	override fun onClientReceived() {
		val keys = LongArray(offsets.size)
		val levels = FloatArray(offsets.size)
		for (i in offsets.indices) {
			val o = offsets[i]
			val dx = (o and 63) - 32
			val dy = ((o shr 6) and 63) - 32
			val dz = ((o shr 12) and 63) - 32
			keys[i] = BlockPos.asLong(baseX + dx, baseY + dy, baseZ + dz)
			levels[i] = milli[i] / 1000f
		}
		RotificationView.set(keys, levels)
	}
}

object RotificationView {
	@Volatile private var cells = Long2FloatOpenHashMap()

	fun set(keys: LongArray, levels: FloatArray) {
		val m = Long2FloatOpenHashMap(keys.size)
		for (i in keys.indices) m.put(keys[i], levels[i])
		cells = m
	}

	fun clear() { cells = Long2FloatOpenHashMap() }

	fun cellLevel(cx: Int, cy: Int, cz: Int): Float = cells.get(BlockPos.asLong(cx, cy, cz))

	fun snapshot(): Long2FloatOpenHashMap = cells

	fun sample(x: Double, y: Double, z: Double): Float {
		val cells = cells
		if (cells.isEmpty()) return 0f

		val fx = x / 8.0 - 0.5
		val fy = y / 8.0 - 0.5
		val fz = z / 8.0 - 0.5
		val ix = floor(fx).toInt()
		val iy = floor(fy).toInt()
		val iz = floor(fz).toInt()
		val tx = (fx - ix).toFloat()
		val ty = (fy - iy).toFloat()
		val tz = (fz - iz).toFloat()

		fun c(dx: Int, dy: Int, dz: Int) = cells.get(BlockPos.asLong(ix + dx, iy + dy, iz + dz))
		fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

		val x00 = lerp(c(0, 0, 0), c(1, 0, 0), tx)
		val x10 = lerp(c(0, 1, 0), c(1, 1, 0), tx)
		val x01 = lerp(c(0, 0, 1), c(1, 0, 1), tx)
		val x11 = lerp(c(0, 1, 1), c(1, 1, 1), tx)
		return lerp(lerp(x00, x10, ty), lerp(x01, x11, ty), tz)
	}
}
