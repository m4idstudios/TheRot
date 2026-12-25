package dev.doctorm4id.rot.systems.rotification

import dev.doctorm4id.m4id.ext.isNotSolid
import dev.doctorm4id.rot.content.ModContent
import dev.doctorm4id.rot.systems.CursorManager
import dev.doctorm4id.rot.systems.InfestationSystem
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.saveddata.SavedData
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt

// Should prob sort this ngl... aurgh
// gonna krill someone, forbid thy god shall only know knwoledghe OF CUSFAKCING

// I will litterally cry if someone fumkin steals this and/or feeds it into ai...
// this is prob my most biggest singular thingie.

object RotLevel {
	const val CLEAN = 0.0f
	const val LOW = 1f
	const val MODERATE = 10f
	const val HIGH = 35f
	const val HOTSPOT = 75f
}

enum class RotGrade {
	CLEAN,
	LOW,
	MODERATE,
	HIGH,
	HOTSPOT
}

fun grade(rotLvl: Float): RotGrade = when {
	rotLvl >= RotLevel.HOTSPOT -> RotGrade.HOTSPOT
	rotLvl >= RotLevel.HIGH -> RotGrade.HIGH
	rotLvl >= RotLevel.MODERATE -> RotGrade.MODERATE
	rotLvl >= RotLevel.LOW -> RotGrade.LOW
	else -> RotGrade.CLEAN
}

fun debug(rotLvl: Float): Float = when {
	rotLvl >= RotLevel.HOTSPOT -> 1f
	rotLvl >= RotLevel.HIGH -> .75f
	rotLvl >= RotLevel.MODERATE -> .5f
	rotLvl >= RotLevel.LOW -> .25f
	else -> .0f
}

class RotificationField : SavedData() {

	private val levels = Long2FloatOpenHashMap()
	private val stamps = Long2LongOpenHashMap()
	val active = LongOpenHashSet()
	var passIndex = 0

/*	fun levelAt(cell: Long, now: Long): Float {
		if (!levels.containsKey(cell)) return 0f
		val dt = (now - stamps.get(cell)).coerceAtLeast(0L)
		return (levels.get(cell) * exp(-DECAY_PER_TICK * dt)).toFloat()
	}*/

	fun levelAt(cell: Long, now: Long): Float {
		return if (levels.containsKey(cell)) levels.get(cell) else 0f
	}

	fun setLevel(cell: Long, value: Float, now: Long) {
		if (value < EPSILON) {
			levels.remove(cell)
			stamps.remove(cell)
			active.remove(cell)
		} else {
			levels.put(cell, value)
			stamps.put(cell, now)
			if (value >= RotLevel.LOW) active.add(cell) else active.remove(cell)
		}
		setDirty()
	}

	fun add(cell: Long, amount: Float, now: Long) = setLevel(cell, levelAt(cell, now) + amount, now)

	fun cells(): LongArray = levels.keys.toLongArray()

	override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
		val keys = levels.keys.toLongArray()
		val values = IntArray(keys.size) { levels.get(keys[it]).toRawBits() }
		val times = LongArray(keys.size) { stamps.get(keys[it]) }
		tag.putLongArray("cells", keys)
		tag.putIntArray("levels", values)
		tag.putLongArray("stamps", times)
		return tag
	}

	companion object {
		const val HALF_LIFE_TICKS = 72_000.0
		private val DECAY_PER_TICK = ln(2.0) / HALF_LIFE_TICKS
		private const val EPSILON = 0.05f

		fun cellOf(pos: BlockPos): Long = BlockPos.asLong(pos.x shr 3, pos.y shr 3, pos.z shr 3)

		private fun load(tag: CompoundTag, registries: HolderLookup.Provider): RotificationField {
			val field = RotificationField()
			val keys = tag.getLongArray("cells")
			val values = tag.getIntArray("levels")
			val times = tag.getLongArray("stamps")
			for (i in keys.indices) {
				val v = Float.fromBits(values[i])
				field.levels.put(keys[i], v)
				field.stamps.put(keys[i], times[i])
				if (v >= RotLevel.LOW) field.active.add(keys[i])
			}
			return field
		}

		private val FACTORY = Factory(::RotificationField, ::load, null)

		fun get(level: ServerLevel): RotificationField =
			level.dataStorage.computeIfAbsent(FACTORY, "rot_rotification")
	}
}

object RotificationSystem {
	private const val PASS_INTERVAL = 20L
	private const val MAX_CELLS_PER_PASS = 128
	private const val DIFFUSE_SHARE = 0.05f
	private const val MAX_CURSORS = 1128

	fun setAt(level: ServerLevel, pos: BlockPos, amount: Float) {
		RotificationField.get(level).setLevel(RotificationField.cellOf(pos), amount, level.gameTime)
	}

	fun addAt(level: ServerLevel, pos: BlockPos, amount: Float) {
		RotificationField.get(level).add(RotificationField.cellOf(pos), amount, level.gameTime)
	}

	fun levelAt(level: ServerLevel, pos: BlockPos): Float =
		RotificationField.get(level).levelAt(RotificationField.cellOf(pos), level.gameTime)

	fun addSphere(level: ServerLevel, center: BlockPos, radius: Int, amount: Float) {
		val field = RotificationField.get(level)
		val now = level.gameTime
		val reach = (radius + 6).toDouble()
		for (cx in ((center.x - radius) shr 3)..((center.x + radius) shr 3)) {
			for (cy in ((center.y - radius) shr 3)..((center.y + radius) shr 3)) {
				for (cz in ((center.z - radius) shr 3)..((center.z + radius) shr 3)) {
					val dx = ((cx shl 3) + 4 - center.x).toDouble()
					val dy = ((cy shl 3) + 4 - center.y).toDouble()
					val dz = ((cz shl 3) + 4 - center.z).toDouble()
					val dist = sqrt(dx * dx + dy * dy + dz * dz)
					if (dist > reach) continue
					val falloff = (1.0 - dist / reach).toFloat()
					field.add(BlockPos.asLong(cx, cy, cz), amount * falloff, now)
				}
			}
		}
	}

	fun cleanse(level: ServerLevel, pos: BlockPos, amount: Float) {
		val field = RotificationField.get(level)
		val cell = RotificationField.cellOf(pos)
		val now = level.gameTime
		field.setLevel(cell, field.levelAt(cell, now) - amount, now)
	}

	fun tick(level: ServerLevel) {
		val now = level.gameTime
		if (now % PASS_INTERVAL != 0L) return

		val field = RotificationField.get(level)

		val cells = field.active.toLongArray()
		if (cells.isNotEmpty()) {
			val budget = minOf(cells.size, MAX_CELLS_PER_PASS)
			val start = field.passIndex % cells.size
			field.passIndex = (start + budget) % cells.size
			for (i in 0 until budget) processCell(level, field, cells[(start + i) % cells.size], now)
		}
/*		val cells = field.active.toLongArray()
		var processed = 0
		for (cell in cells) {
			if (processed++ >= MAX_CELLS_PER_PASS) break

			val lvl = field.levelAt(cell, now)
			if (lvl < RadLevel.LOW) {
				field.setLevel(cell, lvl, now)
				continue
			}

			diffuse(field, cell, lvl, now)
			if (lvl >= RadLevel.MEDIUM) trySpawnCursor(level, cell, lvl)
		}*/

		for (player in level.players()) applyToPlayer(player, field, now)
	}

	private fun processCell(level: ServerLevel, field: RotificationField, cell: Long, now: Long) {
		val lvl = field.levelAt(cell, now)
		if (lvl < RotLevel.LOW) {
			field.setLevel(cell, lvl, now)
			return
		}

		if (lvl >= RotLevel.MODERATE) diffuse(field, cell, lvl, now)

		//if (lvl >= RotLevel.MODERATE) infection(level, cell, lvl)
		//if (lvl >= RotLevel.LOW) infectionGAS(level, cell, lvl)
		//if (lvl >= RotLevel.MODERATE) trySpawnCursor(level, cell, lvl)
	}

	private fun diffuse(field: RotificationField, cell: Long, lvl: Float, now: Long) {
		val out = lvl * DIFFUSE_SHARE
		val each = out / 6f
		val x = BlockPos.getX(cell)
		val y = BlockPos.getY(cell)
		val z = BlockPos.getZ(cell)
		for (dir in Direction.entries) {
			field.add(BlockPos.asLong(x + dir.stepX, y + dir.stepY, z + dir.stepZ), each, now)
		}
		field.setLevel(cell, lvl - out, now)
	}

	private fun infection(level: ServerLevel, cell: Long, lvl: Float) {
		val x = (BlockPos.getX(cell) shl 3) + level.random.nextInt(8)
		val z = (BlockPos.getZ(cell) shl 3) + level.random.nextInt(8)
		val top = (BlockPos.getY(cell) shl 3) + 7

		val pos = BlockPos.MutableBlockPos(x, top, z)
		if (!level.hasChunkAt(pos)) return

		repeat(8) {
			val state = level.getBlockState(pos)
			if (state.canOcclude()) {
				if (!state.`is`(ModContent.BlockTags.ROT_FAMILY)) {
					InfestationSystem.infestPosition(level, pos.immutable())
					return
				}
			}
			pos.move(Direction.DOWN)
		}
	}

	fun ServerLevel.hasSolidNeighbor(pos: BlockPos): Boolean {
		val checkPos = BlockPos.MutableBlockPos()
		for (dir in Direction.entries) {
			checkPos.setWithOffset(pos, dir)
			if (getBlockState(checkPos).canOcclude()) {
				return true
			}
			if (getBlockState(checkPos).`is`(ModContent.BlockTags.ROT_FAMILY)) {
				return true
			}
		}
		return false
	}

	private fun infectionGAS(level: ServerLevel, cell: Long, lvl: Float) {
		val x = (BlockPos.getX(cell) shl 3) + level.random.nextInt(8)
		val z = (BlockPos.getZ(cell) shl 3) + level.random.nextInt(8)
		val top = (BlockPos.getY(cell) shl 3) + 7
		val bottom = (BlockPos.getZ(cell) shl 3)

		val pos = BlockPos.MutableBlockPos(x, top, z)
		if (!level.hasChunkAt(pos)) return

		repeat(8) {
			val state = level.getBlockState(pos)

			if (pos.isNotSolid(level) && !state.`is`(ModContent.BlockTags.ROT_FAMILY) && level.hasSolidNeighbor(pos)) {
				level.setBlockAndUpdate(pos.immutable(), ModContent.ROTIFICATION_GAS.defaultBlockState())
			}

			pos.move(Direction.DOWN)
		}
	}

	private fun trySpawnCursor(level: ServerLevel, cell: Long, lvl: Float) {
		if (CursorManager.list.size >= MAX_CURSORS) return

		val chance = (lvl / RotLevel.HIGH).coerceIn(0.1f, 1f) * 0.25f
		if (level.random.nextFloat() > chance) return

		val x = (BlockPos.getX(cell) shl 3) + level.random.nextInt(8)
		val z = (BlockPos.getZ(cell) shl 3) + level.random.nextInt(8)
		val top = (BlockPos.getY(cell) shl 3) + 7

		val cursorPos = BlockPos.MutableBlockPos(x, top, z)
		if (!level.hasChunkAt(cursorPos)) return

		repeat(8) {
			if (level.getBlockState(cursorPos).canOcclude()) {
				CursorManager.createSurfaceInfectorVirtualCursor(level, cursorPos.immutable())
				return
			}
			cursorPos.move(Direction.DOWN)
		}
	}

	private const val SEND_RADIUS_H = 12   // cells (8 blocks each)
	private const val SEND_RADIUS_V = 6
	// The M4id codec sends a string, and Minecraft caps those at 32767 chars. Each cell costs ~14 chars.
	private const val MAX_CELLS_SENT = 1500
	private const val SEND_TOLERANCE = 0.001f
	private val lastCells = HashMap<java.util.UUID, Long2FloatOpenHashMap>()

	private fun sameWithin(a: Long2FloatOpenHashMap, b: Long2FloatOpenHashMap, tolerance: Float): Boolean {
		if (a.size != b.size) return false
		val it = a.long2FloatEntrySet().fastIterator()
		while (it.hasNext()) {
			val e = it.next()
			if (!b.containsKey(e.longKey) || Math.abs(e.floatValue - b.get(e.longKey)) > tolerance) return false
		}
		return true
	}

	private fun sendCells(player: ServerPlayer, field: RotificationField, now: Long) {
		val pcx = player.blockX shr 3
		val pcy = player.blockY shr 3
		val pcz = player.blockZ shr 3
		var out = Long2FloatOpenHashMap()
		for (cell in field.cells()) {
			val cx = BlockPos.getX(cell)
			val cy = BlockPos.getY(cell)
			val cz = BlockPos.getZ(cell)
			if (abs(cx - pcx) > SEND_RADIUS_H || abs(cz - pcz) > SEND_RADIUS_H || abs(cy - pcy) > SEND_RADIUS_V) continue
			val lvl = field.levelAt(cell, now)
			if (lvl >= 0.01f) out.put(cell, lvl)
		}

		if (out.size > MAX_CELLS_SENT) {
			val nearest = out.keys.toLongArray().sortedBy {
				val dx = BlockPos.getX(it) - pcx
				val dy = BlockPos.getY(it) - pcy
				val dz = BlockPos.getZ(it) - pcz
				dx * dx + dy * dy + dz * dz
			}.take(MAX_CELLS_SENT)
			val capped = Long2FloatOpenHashMap()
			for (k in nearest) capped.put(k, out.get(k))
			out = capped
		}

		if (sameWithin(out, lastCells[player.uuid] ?: Long2FloatOpenHashMap(), SEND_TOLERANCE)) return
		if (out.isEmpty()) lastCells.remove(player.uuid) else lastCells[player.uuid] = out

		val offsets = IntArray(out.size)
		val milli = IntArray(out.size)
		var i = 0
		val it = out.long2FloatEntrySet().fastIterator()
		while (it.hasNext()) {
			val e = it.next()
			val dx = BlockPos.getX(e.longKey) - pcx
			val dy = BlockPos.getY(e.longKey) - pcy
			val dz = BlockPos.getZ(e.longKey) - pcz
			offsets[i] = (dx + 32) or ((dy + 32) shl 6) or ((dz + 32) shl 12)
			milli[i] = (e.floatValue * 1000f).roundToInt()
			i++
		}
		RotificationCellsMsg(pcx, pcy, pcz, offsets, milli).sendToClient(player)
	}

	private fun applyToPlayer(player: ServerPlayer, field: RotificationField, now: Long) {
		sendCells(player, field, now)

		val lvl = field.levelAt(RotificationField.cellOf(player.blockPosition()), now)
		if (lvl < RotLevel.LOW) return

		if (lvl >= RotLevel.MODERATE) {
			val amplifier = if (lvl >= RotLevel.HIGH) 1 else 0
			//player.addEffect(MobEffectInstance(MobEffects.WITHER, 60, amplifier))
		}
	}
}
