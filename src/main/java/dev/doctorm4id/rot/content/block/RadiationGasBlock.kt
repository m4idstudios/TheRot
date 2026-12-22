package dev.doctorm4id.rot.content.block

import dev.doctorm4id.m4id.ext.isNotSolid
import dev.doctorm4id.rot.content.ModContent
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.TransparentBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState

class RadiationGasBlock(properties: BlockBehaviour.Properties) : Block(properties), Rotted {

	override val radiationAmount: Float = 0.25f

	override fun entityInside(blockState: BlockState, level: Level, blockPos: BlockPos, entity: Entity) {
		super.entityInside(blockState, level, blockPos, entity)
	}

	override fun randomTick(
		blockState: BlockState,
		serverLevel: ServerLevel,
		blockPos: BlockPos,
		randomSource: RandomSource
	) {
		super.randomTick(blockState, serverLevel, blockPos, randomSource)

		if (blockPos.offset(0,-1,0).isNotSolid(serverLevel) && !serverLevel.getBlockState(blockPos.offset(0,-1,0)).`is`(
				ModContent.BlockTags.ROT_FAMILY)) {
			serverLevel.setBlockAndUpdate(blockPos.offset(0,-1,0), ModContent.RADIATION_GAS.defaultBlockState())
			serverLevel.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState())
		}
	}
}
