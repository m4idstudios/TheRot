package dev.doctorm4id.rot.content.block

import dev.doctorm4id.rot.systems.rotification.RotificationSystem
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.state.BlockState

interface Rotted {
	val rotificationAmount: Float
		get() = 0.5F

	fun tickRadiation(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
		RotificationSystem.addAt(level, pos, rotificationAmount)
	}
}
