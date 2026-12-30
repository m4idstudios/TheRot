package dev.doctorm4id.rot.platform.neoforge

import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.TheRotClient
import dev.doctorm4id.rot.content.ModRegistrations
import dev.doctorm4id.rot.content.magic.WoodenStandBlockEntityRenderer
import dev.doctorm4id.rot.systems.rotification.RotificationClientTick
import dev.doctorm4id.rot.systems.rotification.RotificationView
import net.minecraft.client.Minecraft
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.ClientTickEvent

@EventBusSubscriber(modid = TheRot.MOD_ID, value = [Dist.CLIENT])
object NeoforgeClientEventSubscriber {
	@SubscribeEvent
	fun onClientSetup(event: FMLClientSetupEvent) {
		TheRot().onInitializeClient()
	}

	@SubscribeEvent
	fun registerRenderers(event: EntityRenderersEvent.RegisterRenderers) {
		event.registerBlockEntityRenderer(
			ModRegistrations.Magic.WOODEN_STAND_BLOCK_ENTITY,
			{ context -> WoodenStandBlockEntityRenderer(context) }
		)
	}

	@SubscribeEvent
	fun postClientTick(event: ClientTickEvent.Post) {
		RotificationClientTick.tick(Minecraft.getInstance())
	}

	@SubscribeEvent
	fun postClientTick(event: ClientPlayerNetworkEvent.LoggingOut) {
		TheRotClient.reset()
		RotificationView.clear()
	}
}
