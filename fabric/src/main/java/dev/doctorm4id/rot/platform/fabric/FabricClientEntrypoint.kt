package dev.doctorm4id.rot.platform.fabric

import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.content.ModContent
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap
import net.minecraft.client.renderer.RenderType

class FabricClientEntrypoint : ClientModInitializer {

	override fun onInitializeClient() {
		TheRot().onInitializeClient()

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.ROTTED_GRASS,
			RenderType.cutout()
		)

		//"render_type": "minecraft:translucent",
		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.RADIATION_GAS,
			RenderType.translucent()
		)

		BlockRenderLayerMap.INSTANCE.putBlock(
			ModContent.ROTTED_VEIN,
			RenderType.cutout()
		)
	}
}

