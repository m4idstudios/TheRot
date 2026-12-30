package dev.doctorm4id.rot.systems.cursor.cursors

import dev.doctorm4id.m4id.ext.isExposedToAir
import dev.doctorm4id.m4id.ext.neighborsCube
import dev.doctorm4id.rot.content.ModRegistrations
import dev.doctorm4id.rot.systems.cursor.InfestationSystem
import dev.doctorm4id.rot.systems.cursor.VirtualCursor
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState

class VirtualSurfaceInfectorCursor(level: ServerLevel) : VirtualCursor(level) {
	override fun isTarget(level: Level, pos: BlockPos): Boolean {
		val blockState = getWorld().getBlockState(pos)
		return !blockState.`is`(ModRegistrations.BlockTags.ROT_FAMILY) && shouldInfest(level, pos)
	}

	override fun changeBlock(pos: BlockPos) {
		InfestationSystem.infestPosition(getWorld() as ServerLevel, pos)
	}

	override fun isObstructed(state: BlockState, pos: BlockPos): Boolean {

		if (state.isAir) return true

		if (visitedPositions.contains(pos.asLong())) return true

		if ((state.`is`(Blocks.WATER) || state.`is`(Blocks.BUBBLE_COLUMN))) return true

		if (!state.canOcclude()) return true

		return false
	}

	fun shouldInfest(level: Level, pos: BlockPos): Boolean {
		val neighbors = pos.neighborsCube(false).filterNotNull()

		val rotNeighbors = neighbors.count { level.getBlockState(it).`is`(ModRegistrations.BlockTags.ROT_FAMILY) }
		val exposed = if (pos.isExposedToAir(level)) 1.0 else 0.15
		val wetBonus = if (level.getFluidState(pos).isSource) 0.2 else 0.0
		//val distance = if (M4idBlockUtil.getBlockDistanceSquared(origin, pos) < 10 * 10) 1.0 else 0.5

		val ratio = (rotNeighbors / 6.0).coerceIn(0.0, 1.0)
		val strength = ratio * ratio * ratio

		val chance = (0.1 + (0.95 * strength) * exposed)

		val willInfest = level.random.nextDouble() < chance.coerceIn(0.0, 0.95)

		return willInfest
	}

	private var tickCounter = 0

	override fun tick() {
		if (++tickCounter < 5) return
		tickCounter = 0

		super.tick()
	}
}