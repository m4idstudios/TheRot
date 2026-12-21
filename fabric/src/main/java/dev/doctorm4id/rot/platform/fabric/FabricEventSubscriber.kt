package dev.doctorm4id.rot.platform.fabric

import dev.doctorm4id.rot.TheRotCommands
import dev.doctorm4id.rot.event.ExampleEventHandler
import dev.doctorm4id.rot.systems.CursorManager
import dev.doctorm4id.rot.systems.InfestationSystem
import dev.doctorm4id.rot.systems.radiation.RadiationSystem
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity

class FabricEventSubscriber {

	fun registerEvents() {
		ServerLifecycleEvents.SERVER_STOPPING.register {
			CursorManager.clear()
		}

		ServerTickEvents.START_SERVER_TICK.register(ServerTickEvents.StartTick { server ->
			CursorManager.tick()
        })

		ServerTickEvents.END_WORLD_TICK.register { level ->
			RadiationSystem.tick(level)
		}

		CommandRegistrationCallback.EVENT.register(CommandRegistrationCallback(TheRotCommands::register))
	}
}