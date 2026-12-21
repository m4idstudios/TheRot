package dev.doctorm4id.rot.platform.fabric

import dev.doctorm4id.m4id.registration.M4idRegistrar
import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.content.ModContent
import net.fabricmc.api.ModInitializer

class FabricEntrypoint : ModInitializer {

	override fun onInitialize() {
		TheRot().onInitialize()
		FabricEventSubscriber().registerEvents()

		M4idRegistrar.doRegistrationsFor(ModContent)
	}
}