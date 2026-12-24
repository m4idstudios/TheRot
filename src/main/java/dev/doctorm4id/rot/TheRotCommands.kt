package dev.doctorm4id.rot

import com.mojang.brigadier.CommandDispatcher
import dev.doctorm4id.m4id.command.addCommand
import dev.doctorm4id.rot.systems.rotification.RotificationSystem
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

object TheRotCommands {
	fun register(dispatcher: CommandDispatcher<CommandSourceStack>, buildContext: CommandBuildContext, selection: Commands.CommandSelection) {

		dispatcher.addCommand(TheRot.MOD_ID) {

			requires { it.hasPermission(2) }

			"rotification" {
				"debug" {
					"on" {
						this runs {
							TheRotConfig.debug = true
						}
					}
					"off" {
						this runs {
							TheRotConfig.debug = false
						}
					}
				}

				"cell" {
					"get" {
						this runs {
							val player = source.playerOrException
							val rotLvl = RotificationSystem.levelAt(player.serverLevel(), player.blockPosition())
							player.sendSystemMessage(Component.literal("$rotLvl Rotification."))
						}
					}
					"add" {
						argFloat("add") { wat ->
							this runs {
								val player = source.playerOrException
								RotificationSystem.addAt(player.serverLevel(), player.blockPosition(), wat())
								player.sendSystemMessage(Component.literal("Added ${wat()} Rotification."))
							}
						}
					}
					"set" {
						argFloat("set") { wat ->
							this runs {
								val player = source.playerOrException
								RotificationSystem.setAt(player.serverLevel(), player.blockPosition(), wat())
								player.sendSystemMessage(Component.literal("Set ${wat()} Rotification."))
							}
						}
					}
					"remove" {
						argFloat("remove") { wat ->
							this runs {
								val player = source.playerOrException
								RotificationSystem.cleanse(player.serverLevel(), player.blockPosition(), wat())
								player.sendSystemMessage(Component.literal("Removed ${wat()} Rotification."))
							}
						}
					}
				}
			}
		}
	}
}
