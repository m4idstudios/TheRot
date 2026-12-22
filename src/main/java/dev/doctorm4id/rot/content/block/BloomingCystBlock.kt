package dev.doctorm4id.rot.content.block

import dev.doctorm4id.rot.systems.CursorManager
import dev.doctorm4id.rot.systems.radiation.RadiationSystem
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import kotlin.random.Random

class BloomingCystBlock(properties: Properties) : Block(properties), Rotted {

	override val radiationAmount: Float = 2.0f

	override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
		super.randomTick(state, level, pos, random)

/*		if (Random.nextFloat() < 0.15f) {
			CursorManager.createSurfaceInfectorVirtualCursor(level, pos)
		}*/
		tickRadiation(state, level, pos, random)
	}
}
