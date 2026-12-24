package dev.doctorm4id.rot.content.block

import com.mojang.serialization.MapCodec
import dev.doctorm4id.rot.content.ModContent
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.SurfaceRules.state
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape



class RottedFloraBlock(properties : Properties) : BushBlock(properties), Rotted {
	protected val SHAPE: VoxelShape? = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0)
	override val radiationAmount: Float = 0.25F

    override fun mayPlaceOn(blockState: BlockState, blockGetter: BlockGetter, blockPos: BlockPos): Boolean {
		return blockState.`is`(ModContent.ROTTED_BLOCK)
	}

	//? if >= 1.20.5 {
	override fun codec(): MapCodec<out BushBlock?>? {
		return simpleCodec { properties -> RottedFloraBlock(properties) }
	}
	//? }

	override fun getShape(
		blockState: BlockState,
		blockGetter: BlockGetter,
		blockPos: BlockPos,
		collisionContext: CollisionContext
	): VoxelShape? {
		return SHAPE
	}

	override fun randomTick(
		state: BlockState,
		serverLevel: ServerLevel,
		blockPos: BlockPos,
		randomSource: RandomSource
	) {
		super.randomTick(state, serverLevel, blockPos, randomSource)
		tickRadiation(state, serverLevel, blockPos, randomSource)
	}
}
