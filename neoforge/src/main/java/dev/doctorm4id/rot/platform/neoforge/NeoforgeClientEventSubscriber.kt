package dev.doctorm4id.rot.platform.neoforge

import dev.doctorm4id.rot.TheRot
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

@EventBusSubscriber(modid = TheRot.MOD_ID, value = [Dist.CLIENT])
object NeoforgeClientEventSubscriber {

	@SubscribeEvent
	fun onClientSetup(event: FMLClientSetupEvent) {
		TheRot().onInitializeClient()

/*		event.enqueueWork {
			ModRenderLayers.CUTOUT_BLOCKS.forEach { block ->
				ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout())
			}
		}*/
	}
}
