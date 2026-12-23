package dev.doctorm4id.rot.content.block

import dev.doctorm4id.rot.systems.rotification.RadiationSystem
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.state.BlockState

interface Rotted {
	val radiationAmount: Float
		get() = 0.5F

	fun tickRadiation(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
		RadiationSystem.addAt(level, pos, radiationAmount)
	}
}
