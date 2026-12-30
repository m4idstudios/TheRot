package dev.doctorm4id.rot.platform.fabric

import dev.doctorm4id.rot.TheRotCommands
import dev.doctorm4id.rot.systems.cursor.CursorManager
import dev.doctorm4id.rot.systems.rotification.RotificationSystem
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents

class FabricEventSubscriber {
	fun registerEvents() {
		ServerLifecycleEvents.SERVER_STOPPING.register {
			CursorManager.clear()
		}

		ServerTickEvents.END_WORLD_TICK.register { level ->
			CursorManager.tick()
			RotificationSystem.tick(level)
		}

		CommandRegistrationCallback.EVENT.register(CommandRegistrationCallback(TheRotCommands::register))
	}
}