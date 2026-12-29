package dev.doctorm4id.rot.platform.fabric.datagen

import dev.doctorm4id.rot.content.ModContent
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.ModelTemplates

class FabricModModelProvider(output: FabricDataOutput) : FabricModelProvider(output) {
	override fun generateBlockStateModels(blockStateModelGenerator: BlockModelGenerators?) {
		blockStateModelGenerator?.createTrivialCube(ModContent.ROTIFICATION_GAS)
		blockStateModelGenerator?.createSimpleFlatItemModel(ModContent.ROTIFICATION_GAS)
		blockStateModelGenerator?.family(ModContent.ROTTED_BLOCK)
			?.fence(ModContent.ROTTED_FENCE)
			?.slab(ModContent.ROTTED_SLAB)
			?.stairs(ModContent.ROTTED_STAIR)
			?.wall(ModContent.ROTTED_WALL)
	}

	override fun generateItemModels(itemModelGenerator: ItemModelGenerators?) {
		itemModelGenerator?.generateFlatItem(ModContent.CURSOR_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModContent.CHUNK_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModContent.INFEST_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModContent.VINW_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		itemModelGenerator?.generateFlatItem(ModContent.ROTIFICATION_WAND_ITEM, ModelTemplates.FLAT_ITEM)
		//itemModelGenerator?.generateFlatItem(ModContent.CHALK_ITEM, ModelTemplates.FLAT_ITEM)
	}

	override fun getName(): String {
		return "Model Provider"
	}
}
