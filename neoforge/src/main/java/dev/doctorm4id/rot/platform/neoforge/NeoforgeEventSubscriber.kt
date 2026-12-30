package dev.doctorm4id.rot.platform.neoforge

import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.TheRotCommands
import dev.doctorm4id.rot.content.ModRegistrations
import dev.doctorm4id.rot.systems.cursor.CursorManager
import dev.doctorm4id.rot.systems.rotification.RotificationSystem
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.tick.LevelTickEvent
import net.neoforged.neoforge.registries.RegisterEvent

@EventBusSubscriber
object NeoforgeEventSubscriber {
	@SubscribeEvent
	fun registerRegistryContent(evt: RegisterEvent) {
		ModRegistrations.entries.forEach { entry ->
			evt.register(entry.registry.key() as ResourceKey<out Registry<Any>>) {
				it.register(ResourceLocation.fromNamespaceAndPath(TheRot.MOD_ID, entry.itemId), entry.item.value!!)
			}
		}
	}

	@SubscribeEvent
	fun serverTick(event: LevelTickEvent.Post) {
		val level = event.level as? ServerLevel ?: return

		CursorManager.tick()
		RotificationSystem.tick(level)
	}

	@SubscribeEvent
	fun registerCommands(evt: RegisterCommandsEvent) {
		TheRotCommands.register(evt.dispatcher, evt.buildContext, evt.commandSelection)
	}
}
