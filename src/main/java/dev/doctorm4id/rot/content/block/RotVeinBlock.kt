package dev.doctorm4id.rot.content.block

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.SculkVeinBlock
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.SurfaceRules.state

class RotVeinBlock(properties: Properties) : SculkVeinBlock(properties), Rotted {
	override val radiationAmount: Float = 0.25F

	override fun randomTick(
		state: BlockState,
		level: ServerLevel,
		pos: BlockPos,
		random: RandomSource
	) {
		super.randomTick(state, level, pos, random)
		tickRadiation(state, level, pos, random)
	}
}
