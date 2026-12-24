package dev.doctorm4id.rot.content.item

import dev.doctorm4id.m4id.text.textLiteral
import dev.doctorm4id.rot.systems.rotification.RotificationSystem
import dev.doctorm4id.rot.systems.rotification.grade
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level

class RotificationWand(properties : Properties) : Item(properties) {
	override fun useOn(ctx: UseOnContext): InteractionResult {
		val level = ctx.level
		if (level is ServerLevel) {
			val crouching = ctx.player?.isCrouching
			val targetPos: BlockPos = ctx.clickedPos

			if (crouching!!) { RotificationSystem.addAt(level, targetPos, 10F) }

			if (!crouching) { RotificationSystem.addAt(level, targetPos, 1F) }

			return InteractionResult.SUCCESS
		}

		return InteractionResult.SUCCESS
	}

	override fun appendHoverText(
		itemStack: ItemStack,
		tooltipContext: TooltipContext,
		list: List<Component>,
		tooltipFlag: TooltipFlag
	) {
		val tooltip = list as MutableList<Component>

		tooltip.add(Component.translatable("tooltip.rot.rotification_wand"))
	}

	override fun inventoryTick(itemStack: ItemStack, level: Level, entity: Entity, i: Int, bl: Boolean) {
		if (!level.isClientSide && entity is Player) {
			val radLvl = RotificationSystem.levelAt(level as ServerLevel, entity.blockPosition())

			val message = textLiteral("[ $radLvl ]") {
				addLiteral(" ${grade(radLvl)} Rotification Level")
			}

			entity.displayClientMessage(message, true)

		}
	}
}
