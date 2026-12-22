package dev.doctorm4id.rot

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.context.CommandContext
import dev.doctorm4id.m4id.M4id
import dev.doctorm4id.m4id.command.addCommand
import dev.doctorm4id.m4id.command.m4idServerCommand
import dev.doctorm4id.m4id.text.sendMessage
import dev.doctorm4id.rot.systems.radiation.RadiationMsg
import dev.doctorm4id.rot.systems.radiation.RadiationSystem
import net.fabricmc.fabric.api.client.screen.v1.Screens.getClient
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

object TheRotCommands {
	fun register(dispatcher: CommandDispatcher<CommandSourceStack>, buildContext: CommandBuildContext, selection: Commands.CommandSelection) {

		dispatcher.addCommand(TheRot.MOD_ID) {

			requires { it.hasPermission(2) }

			"radiation" {
				"cell" {
					"getRadLvl" runs {
						getLocalRadiation(this)
					}
				}

				"client" {
					"setRadLvl" {
						argFloat("radLvl") { radLvl ->
							this runs {
								RadiationMsg(radLvl()).sendToClient(source.playerOrException)
								source.playerOrException.sendSystemMessage(Component.literal("Set Client Radiation Level To " + radLvl()))
							}
						}
					}
				}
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
