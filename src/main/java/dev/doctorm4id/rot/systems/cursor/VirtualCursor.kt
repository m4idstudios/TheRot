package dev.doctorm4id.rot.systems.cursor

import dev.doctorm4id.m4id.M4id
import dev.doctorm4id.m4id.ext.distanceToBlockSquared
import dev.doctorm4id.rot.content.ModRegistrations
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import java.util.ArrayDeque
import java.util.UUID

open class VirtualCursor(var level: ServerLevel) : ICursor {
	companion object {
		private val NEIGHBOR_OFFSETS: Array<BlockPos> = buildList {
			for (x in -1..1) {
				for (y in -1..1) {
					for (z in -1..1) {
						if (x != 0 || y != 0 || z != 0) {
							add(BlockPos(x, y, z))
						}
					}
				}
			}
		}.toTypedArray()
	}

	enum class State { SEARCHING, EXPLORING, FINISHED }

	private var pos: BlockPos = BlockPos.ZERO
	var origin: BlockPos = BlockPos.ZERO
	private var target: BlockPos? = BlockPos.ZERO

	private var state = State.SEARCHING
	private val id: Long = UUID.randomUUID().leastSignificantBits
	private var expired: Boolean = false

	private val creationTime: Long = getWorld().gameTime
	private val searchQueue: ArrayDeque<BlockPos> = ArrayDeque()
	private val positionsSearched: LongOpenHashSet = LongOpenHashSet()
	val visitedPositions: MutableSet<Long> = HashSet()

	protected open fun isTarget(level: Level, pos: BlockPos): Boolean = !getWorld().getBlockState(pos).`is`(ModRegistrations.BlockTags.ROT_FAMILY)
	protected open fun changeBlock(pos: BlockPos) {
		if (getWorld().setBlock(pos, Blocks.BLACK_TERRACOTTA.defaultBlockState(), 3)) {
			onBlockPlaced(pos)
		}
	}
	protected open fun isObstructed(state: BlockState, pos: BlockPos): Boolean = visitedPositions.contains(pos.asLong())
	protected open fun onBlockPlaced(pos: BlockPos) {}
	protected open fun neighborOffsets(): Array<BlockPos> = NEIGHBOR_OFFSETS
	protected open fun usesDirectTargeting(): Boolean = false
	protected open fun findDirectTarget(): BlockPos? = null
	protected open fun onSearchFailed() = setState(State.FINISHED)

	private fun hasExpired(): Boolean {
		return (getWorld().gameTime - creationTime) > M4id.Tick.convertSecondsToTicks(20)
	}

	override fun tick() {
		if (hasExpired()) {
			setState(State.FINISHED)
			return
		}

		if (origin == BlockPos.ZERO) origin = pos

		when (state) {
			State.SEARCHING -> {if (searchTick()) finishSearch(target)}
			State.EXPLORING -> {exploreTick()}
			State.FINISHED -> {setExpired()}
		}
	}

	fun startSearch() {
		searchQueue.clear()
		positionsSearched.clear()
		target = null
		searchQueue.add(pos)
		setState(State.SEARCHING)
	}

	private fun searchTick(): Boolean {
		if (usesDirectTargeting()) {
			target = findDirectTarget()
			return true
		}

		val iterations = 32

		repeat(iterations) {
			if (searchQueue.isEmpty()) return true

			val currentBlock = searchQueue.poll() ?: return@repeat

			// For debugging. TODO: Add later to debugRenderer.
			// level.setBlock(currentBlock, Blocks.WHITE_STAINED_GLASS.defaultBlockState(), 3)

			if (currentBlock != pos && isTarget(level, currentBlock)) {
				target = currentBlock

				return true
			}

			val offsets = neighborOffsets()
			val startIndex = getWorld().random.nextInt(offsets.size)

			for (i in offsets.indices) {
				val offset = offsets[(startIndex + i) % offsets.size]
				val neighbor = currentBlock.offset(offset)
				val longPos = neighbor.asLong()

				if (
					positionsSearched.add(longPos) &&
					!isObstructed(getWorld().getBlockState(neighbor), neighbor)
				) {
					searchQueue.add(neighbor)
				}
			}
		}

		return false
	}

	private fun finishSearch(foundTarget: BlockPos?) {
		if (foundTarget == null) {
			onSearchFailed()
		} else {
			visitedPositions.clear()
			setState(State.EXPLORING)
		}
	}

	private fun exploreTick() {
		val currentTarget = target

		if (currentTarget == null || currentTarget == BlockPos.ZERO) {
			startSearch()
			return
		}

		var minDistanceSq = Long.MAX_VALUE
		val bestPositions = ArrayList<BlockPos>()

		for (offset in neighborOffsets()) {
			val neighbor = pos.offset(offset)

			if (isObstructed(getWorld().getBlockState(neighbor), neighbor))
				continue

			val distSq = neighbor.distanceToBlockSquared(currentTarget)

			if (distSq < minDistanceSq) {
				minDistanceSq = distSq.toLong()
				bestPositions.clear()
				bestPositions.add(neighbor)
			} else if (distSq.toLong() == minDistanceSq) {
				bestPositions.add(neighbor)
			}
		}

		if (bestPositions.isEmpty()) {
			startSearch()
			return
		}

		val next = bestPositions[
			getWorld().random.nextInt(bestPositions.size)
		]

		moveTo(next.x, next.y, next.z)

		if (isTarget(level, pos) && !isObstructed(getWorld().getBlockState(pos), pos)) {
			changeBlock(pos)
			startSearch()
		} else {
			visitedPositions.add(next.asLong())
		}
	}

	override fun getID(): UUID = UUID(0L, id)

	override fun getWorld(): Level = level
	override fun getPos(): BlockPos? = pos
	override fun moveTo(x: Int, y: Int, z: Int) { pos = BlockPos(x, y, z) }
	override fun setState(state: State) { this@VirtualCursor.state = state }

	override fun isExpired(): Boolean = expired
	override fun setExpired() { expired = true }
}