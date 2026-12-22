package dev.doctorm4id.rot.platform.neoforge

import dev.doctorm4id.rot.TheRot
import net.neoforged.fml.common.Mod

@Mod(TheRot.MOD_ID)
class NeoforgeEntryPoint {

	init {
		TheRot().onInitialize()
	}

}
