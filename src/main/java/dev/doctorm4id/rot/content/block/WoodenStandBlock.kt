package dev.doctorm4id.rot.content.block

import com.mojang.serialization.MapCodec
import dev.doctorm4id.rot.content.block.entity.WoodenStandBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

class WoodenStandBlock(properties : Properties) : BaseEntityBlock(properties) {
    companion object {
        val TALL: BooleanProperty = BooleanProperty.create("tall")
        val ACTIVE: BooleanProperty = BooleanProperty.create("active")
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        builder.add(TALL)
        builder.add(ACTIVE)
    }

    init {
        registerDefaultState(defaultBlockState().setValue(TALL, false))
        registerDefaultState(defaultBlockState().setValue(ACTIVE, false))
    }

    protected val SHAPE: VoxelShape = box(3.0, 0.0, 3.0, 13.0, 13.0, 13.0)
    protected val SHAPE_TALL: VoxelShape = box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0)

    override fun getShape(blockState: BlockState, blockGetter: BlockGetter, blockPos: BlockPos, collisionContext: CollisionContext): VoxelShape {
        return if (blockState.getValue(TALL)) SHAPE_TALL else SHAPE
    }

    override fun getRenderShape(blockState: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        return defaultBlockState().setValue(
            TALL,
            context.level.getBlockState(context.clickedPos.above()).block.defaultBlockState().isSolid
        )
    }

    override fun updateShape(blockState: BlockState, direction: Direction, neighborState: BlockState, level: LevelAccessor, blockPos: BlockPos, neighborPos: BlockPos): BlockState {
        return super.updateShape(blockState, direction, neighborState, level, blockPos, neighborPos)
            .setValue(TALL, level.getBlockState(blockPos.above()).block.defaultBlockState().isSolid && !blockState.getValue(ACTIVE))
    }

    override fun codec(): MapCodec<out BaseEntityBlock?>? {
        return simpleCodec(::WoodenStandBlock)
    }

    override fun newBlockEntity(blockPos: BlockPos, blockState: BlockState): BlockEntity {
        return WoodenStandBlockEntity(blockPos, blockState)
    }

    override fun useItemOn(heldStack: ItemStack, blockState: BlockState, level: Level, blockPos: BlockPos, player: Player, hand: InteractionHand, hitResult: BlockHitResult): ItemInteractionResult {
        if (!blockState.getValue(ACTIVE)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (blockState.getValue(TALL)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (heldStack.isEmpty) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION

        val stand = level.getBlockEntity(blockPos) as? WoodenStandBlockEntity ?: return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (!stand.stack.isEmpty) {
            return ItemInteractionResult.CONSUME
        }

        if (!level.isClientSide) {
            stand.setStack(heldStack.copyWithCount(1))
            heldStack.shrink(1)
            return ItemInteractionResult.SUCCESS
        }

        return ItemInteractionResult.CONSUME
    }

    override fun useWithoutItem(blockState: BlockState, level: Level, blockPos: BlockPos, player: Player, hitResult: BlockHitResult): InteractionResult {
        if (blockState.getValue(TALL)) return InteractionResult.PASS

        val stand = level.getBlockEntity(blockPos) as? WoodenStandBlockEntity ?: return InteractionResult.PASS
        if (stand.stack.isEmpty) return InteractionResult.PASS

        if (!level.isClientSide) {
            val stack = stand.stack.copy()
            stand.setStack(ItemStack.EMPTY)
            if (!player.addItem(stack)) {
                player.drop(stack, false)
            }
        }

        return InteractionResult.SUCCESS
    }

    override fun onRemove(blockState: BlockState, level: Level, blockPos: BlockPos, newBlockState: BlockState, movedByPiston: Boolean) {
        if (!blockState.`is`(newBlockState.block)) {
            val stand = level.getBlockEntity(blockPos) as? WoodenStandBlockEntity
            if (stand != null && !stand.stack.isEmpty && !level.isClientSide) {
                level.addFreshEntity(
                    ItemEntity(level, blockPos.x + 0.5, blockPos.y + 0.5, blockPos.z + 0.5, stand.stack.copy())
                )
            }
        }
        super.onRemove(blockState, level, blockPos, newBlockState, movedByPiston)
    }
}