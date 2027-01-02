package dev.doctorm4id.rot

import dev.doctorm4id.m4id.M4id
import dev.doctorm4id.rot.api.rotification.RotificationEffects
import dev.doctorm4id.rot.systems.rotification.RotificationCellsMsg
import net.minecraft.resources.ResourceLocation
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@SuppressWarnings("LoggingSimilarMessage")
class TheRot {
	companion object {
		const val MOD_ID: String = /*$ mod_id*/"rot";
		const val MOD_VERSION: String =  /*$ mod_version*/"0.1.0";
		const val MOD_FRIENDLY_NAME: String =  /*$ mod_name*/"The Rot";

		@JvmField
		val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)
	}

	fun onInitialize() {
		LOGGER.info( "Initializing {} on {}", MOD_ID, M4id.SharedApi.platform )
		LOGGER.debug( "{}: { version: {}; friendly_name: {} }", MOD_ID, MOD_VERSION, MOD_FRIENDLY_NAME )

		TheRotConfig.init()
		RotificationEffects().init()

		if (!System.getProperty("rot.native.path").isNullOrBlank()) {
			LOGGER.info("Rust add function! 1 + 5 = {}", RustMath.add(1, 5))
		}
	}

	fun onInitializeClient() {
		LOGGER.info( "Initializing {} Client on {}", MOD_ID, M4id.SharedApi.platform )
		LOGGER.debug( "{}: { version: {}; friendly_name: {} }", MOD_ID, MOD_VERSION, MOD_FRIENDLY_NAME )

		TheRotConfig.initClient()

		M4id.Message.registerClientMessage<RotificationCellsMsg>(id("radiation_cells"))
	}

	fun id(path: String?): ResourceLocation {
		//? > 1.20.1 {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path!!)
		//?} <= 1.20.1 {
		/*return ResourceLocation(MOD_ID, path!!)
		*///?}
	}
}