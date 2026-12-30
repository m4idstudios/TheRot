package dev.doctorm4id.rot.platform.fabric

import dev.doctorm4id.m4id.registration.M4idRegistrar
import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.content.ModRegistrations
import net.fabricmc.api.ModInitializer

class FabricEntrypoint : ModInitializer {
	override fun onInitialize() {
		TheRot().onInitialize()
		FabricEventSubscriber().registerEvents()

		ModRegistrations.init()
		M4idRegistrar.doRegistrationsFor(TheRot.MOD_ID)
	}
}