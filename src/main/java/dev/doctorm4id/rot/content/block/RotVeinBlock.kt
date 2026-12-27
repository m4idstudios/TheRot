package dev.doctorm4id.rot.content.block

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.SculkVeinBlock
import net.minecraft.world.level.block.state.BlockState

class RotVeinBlock(properties: Properties) : SculkVeinBlock(properties), Rotted {
	override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
		super.randomTick(state, level, pos, random)
		tickRadiation(state, level, pos, random)
	}
}