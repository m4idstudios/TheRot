package dev.doctorm4id.rot.platform.fabric.datagen

import dev.doctorm4id.rot.content.ModRegistrations
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.ModelTemplates

class FabricModModelProvider(output: FabricDataOutput) : FabricModelProvider(output) {
	override fun generateBlockStateModels(blockStateModelGenerator: BlockModelGenerators?) {
		blockStateModelGenerator?.createTrivialCube(ModRegistrations.Rot.ROTIFICATION_GAS)
		blockStateModelGenerator?.createSimpleFlatItemModel(ModRegistrations.Rot.ROTIFICATION_GAS)
		blockStateModelGenerator?.family(ModRegistrations.Rot.ROTTED_BLOCK)
			?.fence(ModRegistrations.Rot.ROTTED_FENCE)
			?.slab(ModRegistrations.Rot.ROTTED_SLAB)
			?.stairs(ModRegistrations.Rot.ROTTED_STAIR)
			?.wall(ModRegistrations.Rot.ROTTED_WALL)
	}

	override fun generateItemModels(itemModelGenerator: ItemModelGenerators?) {
		itemModelGenerator?.generateFlatItem(ModRegistrations.Items.CURSOR_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModRegistrations.Items.CHUNK_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModRegistrations.Items.INFEST_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModRegistrations.Items.VINW_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModRegistrations.Items.ROTIFICATION_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		//itemModelGenerator?.generateFlatItem(ModContent.CHALK_ITEM, ModelTemplates.FLAT_ITEM)
	}

	override fun getName(): String {
		return "Model Provider"
	}
}
