package dev.doctorm4id.rot.platform.fabric

import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.TheRotClient
import dev.doctorm4id.rot.content.ModContent
import dev.doctorm4id.rot.content.block.entity.WoodenStandBlockEntityRenderer
import dev.doctorm4id.rot.systems.rotification.RotificationClientTick
import dev.doctorm4id.rot.systems.rotification.RotificationView
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers

class FabricClientEntrypoint : ClientModInitializer {
	override fun onInitializeClient() {
		TheRot().onInitializeClient()

		BlockEntityRenderers.register(
			ModContent.WOODEN_STAND_BLOCK_ENTITY,
			{ context -> WoodenStandBlockEntityRenderer(context) }
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.CHERRY_STAND_BLOCK,
			RenderType.cutout()
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.OAK_STAND_BLOCK,
			RenderType.cutout()
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.CHALK_BLOCK,
			RenderType.cutout()
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.ROTTED_GRASS,
			RenderType.cutout()
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.ROTIFICATION_GAS,
			RenderType.translucent()
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.ROTTED_VEIN,
			RenderType.cutout()
		)

		ClientTickEvents.END_CLIENT_TICK.register { mc ->
			RotificationClientTick.tick(mc)
		}

		ClientPlayConnectionEvents.DISCONNECT.register { _, _ ->
			TheRotClient.reset()
			RotificationView.clear()
		}
	}
}

