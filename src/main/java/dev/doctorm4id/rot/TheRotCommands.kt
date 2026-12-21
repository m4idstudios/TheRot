package dev.doctorm4id.rot

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.context.CommandContext
import dev.doctorm4id.m4id.M4id
import dev.doctorm4id.m4id.command.addCommand
import dev.doctorm4id.m4id.command.m4idServerCommand
import dev.doctorm4id.rot.systems.radiation.RadiationMsg
import dev.doctorm4id.rot.systems.radiation.RadiationSystem
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

object TheRotCommands {
	fun register(dispatcher: CommandDispatcher<CommandSourceStack>, buildContext: CommandBuildContext, selection: Commands.CommandSelection) {

		dispatcher.addCommand(TheRot.MOD_ID) {

			requires { it.hasPermission(2) }

			"radiation" {
				"getLocalLevel" runs {
					getLocalRadiation(this)
				}
			}

			"fog" {
				"0f"  runs { RadiationMsg(0f).sendToClient(source.playerOrException) }
				"50f" runs { RadiationMsg(50f).sendToClient(source.playerOrException) }
				"100f" runs { RadiationMsg(100f).sendToClient(source.playerOrException) }
			}
		}
	}


	private fun getLocalRadiation(commandContext: CommandContext<CommandSourceStack>) {
		commandContext.run {
			val player = source.playerOrException
			val pos = player.blockPosition()
			val level = player.serverLevel()

			player.sendSystemMessage(Component.literal(RadiationSystem.levelAt(level, pos).toString()))
		}
	}
}
