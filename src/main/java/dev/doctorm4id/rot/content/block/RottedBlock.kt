package dev.doctorm4id.rot.content.block

import dev.doctorm4id.rot.systems.radiation.RadiationSystem
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState

open class RottedBlock(properties : BlockBehaviour.Properties) : Block(properties), Rotted {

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
