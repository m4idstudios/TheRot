package dev.doctorm4id.rot.systems

import dev.doctorm4id.m4id.ext.adjacentNeighbors
import dev.doctorm4id.m4id.ext.isExposedToAir
import dev.doctorm4id.m4id.ext.isNotSolid
import dev.doctorm4id.m4id.ext.neighborsCube
import dev.doctorm4id.rot.content.ModContent
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3

class VirtualVinesCursor(level: ServerLevel) : VirtualCursor(level) {

	override fun neighborOffsets(): Array<BlockPos> = FACE_NEIGHBORS
	override fun usesDirectTargeting(): Boolean = true
	private var failedAttempts = 0
	private val random = level.random
	private var direction = randomDirection()
	private var pendingStep: Vec3? = null
	private var blocksInSegment = 0
	private var blocksUntilTurn = random.nextInt(2) + 10

	private data class Candidate(
		val pos: BlockPos,
		val movement: Vec3,
		val weight: Double
	)

	private val FACE_NEIGHBORS = arrayOf(
		BlockPos(1, 0, 0),
		BlockPos(-1, 0, 0),
		BlockPos(0, 1, 0),
		BlockPos(0, -1, 0),
		BlockPos(0, 0, 1),
		BlockPos(0, 0, -1)
	)

	override fun onSearchFailed() {
		if (failedAttempts++ >= 12) {
			super.onSearchFailed()
			return
		}

		rotateDirection()
		startSearch()
	}

	override fun findDirectTarget(): BlockPos? {
		val current = getPos() ?: return null
		val candidates = mutableListOf<Candidate>()
		pendingStep = null

		for (offset in FACE_NEIGHBORS) {
			val next = current.offset(offset)
			val state = getWorld().getBlockState(next)

			if (isObstructed(state, next)) continue
			if (!isTarget(level, next)) continue

			val movement = Vec3(
				offset.x.toDouble(),
				offset.y.toDouble(),
				offset.z.toDouble()
			)

			val alignment = movement.dot(direction).coerceIn(-1.0, 1.0)
			val normalized = (alignment + 1.0) * 0.5
			val directionalWeight = 0.4 + normalized * normalized * 2.6
			val variation = 0.75 + random.nextDouble() * 0.5

			candidates.add(
				Candidate(next, movement, directionalWeight * variation)
			)
		}

		if (candidates.isEmpty()) return null

		val totalWeight = candidates.sumOf { it.weight }
		var choice = random.nextDouble() * totalWeight

		for ((pos, movement, weight) in candidates) {
			choice -= weight

			if (choice <= 0.0) {
				pendingStep = movement
				return pos
			}
		}

		val last = candidates.last()
		pendingStep = last.movement

		return last.pos
	}

	private fun randomDirection(): Vec3 {
		val yaw = random.nextFloat() * 360f
		val pitch = (random.nextFloat() - 0.5f) * 120f

		return Vec3.directionFromRotation(pitch, yaw).normalize()
	}

	override fun onBlockPlaced(pos: BlockPos) {
		val step = pendingStep
		pendingStep = null

		if (step != null) {
			direction = direction.scale(0.78)
				.add(step.scale(0.22))
				.add(randomDirection().scale(0.06))
				.normalize()
		}

		blocksInSegment++

		if (blocksInSegment >= blocksUntilTurn) {
			rotateDirection()
		}
	}

	private fun rotateDirection() {
		direction = direction.scale(0.62)
			.add(randomDirection().scale(0.38))
			.normalize()

		blocksInSegment = 0
		blocksUntilTurn = random.nextInt(2) + 10
	}

	override fun isTarget(level: Level, pos: BlockPos): Boolean {
		val blockState = getWorld().getBlockState(pos)
		return !blockState.`is`(ModContent.BlockTags.ROT_FAMILY) && shouldInfest(level, pos)
	}

	override fun isObstructed(state: BlockState, pos: BlockPos): Boolean {

		if (state.isAir) return true

		if (visitedPositions.contains(pos.asLong())) return true

		//if ((state.`is`(Blocks.WATER) || state.`is`(Blocks.BUBBLE_COLUMN))) return true

		//if (!state.canOcclude()) return true

		if (!pos.isExposedToAir(level)) return true

		//if (pos.distanceToBlock(origin) > 25) return true

		return false
	}

	fun shouldInfest(level: Level, pos: BlockPos): Boolean {

		val exposed = if (pos.isExposedToAir(level)) 1.0 else 0.001

		val chance = (0.1 + (1.0 * exposed))

		val willInfest = level.random.nextDouble() < chance.coerceIn(0.0, 1.0)

		return true
	}
}

// Temp, will move to M4id sometime.
fun BlockPos.isExposedToAirAdjacent(level: Level): Boolean =
	adjacentNeighbors().any { neighbor ->
		level.getBlockState(neighbor).isNotSolid(level, neighbor)
	}
