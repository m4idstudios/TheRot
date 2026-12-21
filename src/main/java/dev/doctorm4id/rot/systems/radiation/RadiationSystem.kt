package dev.doctorm4id.rot.systems.radiation

import dev.doctorm4id.m4id.ext.adjacentNeighbors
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
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.saveddata.SavedData
import org.joml.Vector3f
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sqrt

object RadLevel {
	const val LOW = 10f
	const val MEDIUM = 40f
	const val HIGH = 100f
}

class RadiationField : SavedData() {

	private val levels = Long2FloatOpenHashMap()
	private val stamps = Long2LongOpenHashMap()
	val active = LongOpenHashSet()
	var passIndex = 0

	fun levelAt(cell: Long, now: Long): Float {
		if (!levels.containsKey(cell)) return 0f
		val dt = (now - stamps.get(cell)).coerceAtLeast(0L)
		return (levels.get(cell) * exp(-DECAY_PER_TICK * dt)).toFloat()
	}

	fun setLevel(cell: Long, value: Float, now: Long) {
		if (value < EPSILON) {
			levels.remove(cell)
			stamps.remove(cell)
			active.remove(cell)
		} else {
			levels.put(cell, value)
			stamps.put(cell, now)
			if (value >= RadLevel.LOW) active.add(cell) else active.remove(cell)
		}
		setDirty()
	}

	fun add(cell: Long, amount: Float, now: Long) = setLevel(cell, levelAt(cell, now) + amount, now)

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

		private fun load(tag: CompoundTag, registries: HolderLookup.Provider): RadiationField {
			val field = RadiationField()
			val keys = tag.getLongArray("cells")
			val values = tag.getIntArray("levels")
			val times = tag.getLongArray("stamps")
			for (i in keys.indices) {
				val v = Float.fromBits(values[i])
				field.levels.put(keys[i], v)
				field.stamps.put(keys[i], times[i])
				if (v >= RadLevel.LOW) field.active.add(keys[i])
			}
			return field
		}

		private val FACTORY = Factory(::RadiationField, ::load, null)

		fun get(level: ServerLevel): RadiationField =
			level.dataStorage.computeIfAbsent(FACTORY, "rot_radiation")
	}
}

object RadiationSystem {

	private const val PASS_INTERVAL = 20L
	private const val MAX_CELLS_PER_PASS = 128
	private const val DIFFUSE_SHARE = 0.25f
	private const val MAX_CURSORS = 1128

	fun addAt(level: ServerLevel, pos: BlockPos, amount: Float) {
		RadiationField.get(level).add(RadiationField.cellOf(pos), amount, level.gameTime)
	}

	fun levelAt(level: ServerLevel, pos: BlockPos): Float =
		RadiationField.get(level).levelAt(RadiationField.cellOf(pos), level.gameTime)

	fun addSphere(level: ServerLevel, center: BlockPos, radius: Int, amount: Float) {
		val field = RadiationField.get(level)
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
		val field = RadiationField.get(level)
		val cell = RadiationField.cellOf(pos)
		val now = level.gameTime
		field.setLevel(cell, field.levelAt(cell, now) - amount, now)
	}

	fun tick(level: ServerLevel) {
		val now = level.gameTime
		if (now % PASS_INTERVAL != 0L) return

		val field = RadiationField.get(level)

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

	private fun processCell(level: ServerLevel, field: RadiationField, cell: Long, now: Long) {
		val lvl = field.levelAt(cell, now)
		if (lvl < RadLevel.LOW) {
			field.setLevel(cell, lvl, now)
			return
		}

		diffuse(field, cell, lvl, now)
		if (lvl >= RadLevel.MEDIUM) infection(level, cell, lvl)
		if (lvl >= RadLevel.LOW) infectionGAS(level, cell, lvl)
		if (lvl >= RadLevel.HIGH) trySpawnCursor(level, cell, lvl)
	}

	private fun diffuse(field: RadiationField, cell: Long, lvl: Float, now: Long) {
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
				level.setBlockAndUpdate(pos.immutable(), ModContent.RADIATION_GAS.defaultBlockState())
			}

			pos.move(Direction.DOWN)
		}
	}

	private fun trySpawnCursor(level: ServerLevel, cell: Long, lvl: Float) {
		if (CursorManager.list.size >= MAX_CURSORS) return

		val chance = (lvl / RadLevel.HIGH).coerceIn(0.1f, 1f) * 0.25f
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

	private val lastSent = HashMap<java.util.UUID, Float>()

	private fun applyToPlayer(player: ServerPlayer, field: RadiationField, now: Long) {
		val lvl = field.levelAt(RadiationField.cellOf(player.blockPosition()), now)

		val prev = lastSent[player.uuid] ?: 0f
		if (abs(lvl - prev) >= 0.5f || (lvl == 0f && prev != 0f)) {
			RadiationMsg(lvl).sendToClient(player)
			if (lvl < RadLevel.LOW) lastSent.remove(player.uuid) else lastSent[player.uuid] = lvl
		}

		if (lvl >= RadLevel.LOW) {
			val amplifier = if (lvl >= RadLevel.HIGH) 1 else 0
			player.addEffect(MobEffectInstance(MobEffects.WITHER, 60, amplifier))
		}
	}
}
