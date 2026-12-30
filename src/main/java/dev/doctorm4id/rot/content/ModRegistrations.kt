package dev.doctorm4id.rot.content

import dev.doctorm4id.m4id.ext.ResourceLocation
import dev.doctorm4id.m4id.registration.M4idAutoRegistrar
import dev.doctorm4id.m4id.registration.M4idRegistrar
import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.content.items.*
import dev.doctorm4id.rot.content.rot.RotRegistration
import dev.doctorm4id.rot.content.magic.MagicRegistration
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.tags.TagKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block

object ModRegistrations : M4idAutoRegistrar {
	override fun getId(): String = TheRot.MOD_ID

	val Rot: RotRegistration by lazy {
		RotRegistration
	}

	val Items: ItemsRegistration by lazy {
		ItemsRegistration
	}

	val Magic: MagicRegistration by lazy {
		MagicRegistration
	}

	val all: List<M4idAutoRegistrar> = listOf(
		ModRegistrations,
		ItemsRegistration,
		RotRegistration,
		MagicRegistration,
	)

	fun init() {
		all.forEach { M4idRegistrar[it] }
	}

	val entries
		get() = all.flatMap { M4idRegistrar[it].content }

	private val ROT_TAB by M4idRegistrar.register(
		this,
		BuiltInRegistries.CREATIVE_MODE_TAB,
		"rot",
		lazy {
			CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.title(Component.translatable("itemGroup.rot"))
				.icon { ItemStack(RotRegistration.BLOOMING_CYST_ITEM) }
				.displayItems { _, output ->
					BuiltInRegistries.ITEM
						.filter { item ->
							BuiltInRegistries.ITEM.getKey(item).namespace == TheRot.MOD_ID
						}
						.forEach { output.accept(it) }
				}
				.build()
		}
	)

	object BlockTags {
		val ROT_FAMILY: TagKey<Block> = create("rot_family")

		private fun create(name: String): TagKey<Block> {
			return TagKey.create(Registries.BLOCK, ResourceLocation(getId(), name))
		}

		private fun createMinecraft(name: String): TagKey<Block> {
			return TagKey.create(Registries.BLOCK, ResourceLocation("minecraft", name))
		}
	}
}