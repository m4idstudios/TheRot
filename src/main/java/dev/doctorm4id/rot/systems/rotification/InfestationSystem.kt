package dev.doctorm4id.rot.systems.cursor

import dev.doctorm4id.m4id.M4id
import dev.doctorm4id.m4id.ext.isSolid
import dev.doctorm4id.rot.content.ModRegistrations
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.SculkChargeParticleOptions
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property

object InfestationSystem {
	private val randomCyst = M4id.Pool<Block>().apply {
		addEntry(ModRegistrations.Rot.ROTTED_BLOCK, 200)
		addEntry(ModRegistrations.Rot.BLOOMING_CYST_BLOCK, 10)
	}

	private val randomFlora = M4id.Pool<Block>().apply {
		addEntry(Blocks.AIR, 70)
		addEntry(ModRegistrations.Rot.ROTTED_GRASS, 10)
	}

	fun infestPosition(level: ServerLevel, pos: BlockPos) {
		level.playSound(
			null, pos,
			SoundEvents.SCULK_BLOCK_SPREAD,
			SoundSource.BLOCKS,
			2.0f, 0.4f + level.random.nextFloat() * 0.8f
		)

		level.sendParticles(
			SculkChargeParticleOptions(5.0f),
			pos.x + 0.5, pos.y + 0.5, pos.z + 0.5,
			4, 0.1, 0.1, 0.1, 0.2
		)

		infestBlock(level, pos)
		placeFlora(level, pos)
	}

	private fun infestBlock(level: ServerLevel, pos: BlockPos) {
		val oldState = level.getBlockState(pos)

		val targetBlock = when (oldState.block) {
			is StairBlock -> ModRegistrations.Rot.ROTTED_STAIR
			is SlabBlock -> ModRegistrations.Rot.ROTTED_SLAB
			is LeavesBlock -> ModRegistrations.Rot.ROTTED_LEAVES
			is FenceBlock -> ModRegistrations.Rot.ROTTED_FENCE
			is WallBlock -> ModRegistrations.Rot.ROTTED_WALL

			else -> {
				if (!oldState.canOcclude()) return
				randomCyst.getRandomEntry() ?: return
			}
		}

		var newState = copySharedProperties(oldState, targetBlock.defaultBlockState())

		if (oldState.block is LeavesBlock) {
			newState = newState.setValue(LeavesBlock.PERSISTENT, true)
		}

		removeVeinsAttachedTo(level, pos)
		level.setBlockAndUpdate(pos, newState)
		placeVeinAroundBlock(level, pos)
	}

	// TODO: maybe add these two to M4id...
	private fun copySharedProperties(source: BlockState, target: BlockState): BlockState {
		var result = target

		for (property in target.properties) {
			if (source.hasProperty(property)) {
				result = copyProperty(source, result, property)
			}
		}

		return result
	}
	private fun <T : Comparable<T>> copyProperty(source: BlockState, target: BlockState, property: Property<T>): BlockState {
		return target.setValue(property, source.getValue(property))
	}

	private fun placeFlora(level: ServerLevel, pos: BlockPos) {
		val flora = randomFlora.getRandomEntry() ?: return
		val offsetPos = pos.above()
		val blockAbove = level.getBlockState(offsetPos)

		if (level.getBlockState(offsetPos).block.defaultBlockState().isAir && !flora.defaultBlockState().isAir && pos.isSolid(level)) {
			level.setBlockAndUpdate(offsetPos, flora.defaultBlockState())
		} else if (flora.defaultBlockState().isAir && blockAbove.`is`(BlockTags.FLOWERS) || blockAbove.block is BushBlock || blockAbove.`is`(BlockTags.CROPS)) {
			level.destroyBlock(offsetPos, false)
		}
	}

	private fun removeVeinsAttachedTo(level: ServerLevel, pos: BlockPos) {
		for (direction in Direction.entries) {
			val veinPos = pos.relative(direction)
			val veinState = level.getBlockState(veinPos)

			if (!veinState.`is`(ModRegistrations.Rot.ROTTED_VEIN) && !veinState.`is`(Blocks.SCULK_VEIN)) continue

			val face = MultifaceBlock.getFaceProperty(direction.opposite)

			if (!veinState.getValue(face)) continue

			val newState = veinState.setValue(face, false)

			if (Direction.entries.any { newState.getValue(MultifaceBlock.getFaceProperty(it)) }) {
				level.setBlock(veinPos, newState, Block.UPDATE_ALL)
			} else {
				level.setBlock(veinPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)
			}
		}
	}

	fun placeVeinAroundBlock(level: ServerLevel, pos: BlockPos) {
		for (direction in Direction.entries) {
			val adjacentPos = pos.relative(direction)
			val adjacentState = level.getBlockState(adjacentPos)

			if (adjacentState.isAir) continue
			if (adjacentState.`is`(ModRegistrations.BlockTags.ROT_FAMILY)) continue

			placeVeinsOnBlock(level, adjacentPos, direction)
		}
	}

	private fun placeVeinsOnBlock(level: ServerLevel, blockPos: BlockPos, sourceDirection: Direction) {
		for (face in Direction.entries) {
			if (face == sourceDirection) continue

			val supportState = level.getBlockState(blockPos)
			if (!supportState.isFaceSturdy(level, blockPos, face)) continue

			val veinPos = blockPos.relative(face)
			val veinState = level.getBlockState(veinPos)

			if (!veinState.isAir && !veinState.`is`(ModRegistrations.Rot.ROTTED_VEIN)) continue

			val property = MultifaceBlock.getFaceProperty(face.opposite)

			val newState = if (veinState.`is`(ModRegistrations.Rot.ROTTED_VEIN)) {
				veinState.setValue(property, true)
			} else {
				ModRegistrations.Rot.ROTTED_VEIN.defaultBlockState().setValue(property, true)
			}

			level.setBlockAndUpdate(veinPos, newState)
		}
	}
}