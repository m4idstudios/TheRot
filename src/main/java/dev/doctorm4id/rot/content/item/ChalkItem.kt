package dev.doctorm4id.rot.content.item

import dev.doctorm4id.rot.content.block.WoodenStandBlock.Companion.ACTIVE
import dev.doctorm4id.rot.content.block.entity.WoodenStandBlockEntity
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

class ChalkItem(block: Block, properties: Properties) : BlockItem(block, properties) {
    override fun place(ctx: BlockPlaceContext): InteractionResult {
        val result = super.place(ctx)
        if (!result.consumesAction()) return result

        val stack = ctx.itemInHand
        val player = ctx.player
        val pos: BlockPos = ctx.clickedPos

/*        if (context.level.getBlockEntity(pos) is WoodenStandBlockEntity) {
            return InteractionResult.FAIL
        }*/

        if (player?.abilities?.instabuild == true) return result

        stack.grow(1)
        if (player != null) {
            val equipmentSlot = if (ctx.hand == InteractionHand.MAIN_HAND) {
                EquipmentSlot.MAINHAND
            } else {
                EquipmentSlot.OFFHAND
            }
            stack.hurtAndBreak(2, player, equipmentSlot)
        } else if (!ctx.level.isClientSide) {
            val damage = stack.damageValue + 2
            if (damage >= stack.maxDamage) {
                stack.shrink(1)
            } else {
                stack.damageValue = damage
            }
        }

        return result
    }

    override fun useOn(ctx: UseOnContext): InteractionResult {
        val level = ctx.level
        val stack = ctx.itemInHand
        val player = ctx.player
        val pos: BlockPos = ctx.clickedPos
        val state: BlockState = level.getBlockState(pos)

        if (ctx.level.isClientSide && level.getBlockEntity(pos) is WoodenStandBlockEntity && !state.getValue(ACTIVE)) {
            if (player?.abilities?.instabuild == true) return InteractionResult.SUCCESS

            val equipmentSlot = if (ctx.hand == InteractionHand.MAIN_HAND) {
                EquipmentSlot.MAINHAND
            } else {
                EquipmentSlot.OFFHAND
            }
            stack.hurtAndBreak(2, player!!, equipmentSlot)

            return InteractionResult.SUCCESS
        } else if (!ctx.level.isClientSide && level.getBlockEntity(pos) is WoodenStandBlockEntity && !state.getValue(ACTIVE)) {
            level.setBlockAndUpdate(pos, state.setValue(ACTIVE, true))

            if (player?.abilities?.instabuild == true) return InteractionResult.SUCCESS

            val damage = stack.damageValue + 2
            if (damage >= stack.maxDamage) {
                stack.shrink(1)
            } else {
                stack.damageValue = damage
            }

            return InteractionResult.SUCCESS
        }

        return place(BlockPlaceContext(ctx))
    }

    override fun appendHoverText(itemStack: ItemStack, tooltipContext: TooltipContext, list: List<Component>, tooltipFlag: TooltipFlag) {
        val tooltip = list as MutableList<Component>

        tooltip.add(Component.translatable("tooltip.rot.chalk"))
    }
}