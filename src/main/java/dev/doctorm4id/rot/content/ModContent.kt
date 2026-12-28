package dev.doctorm4id.rot.content

import dev.doctorm4id.m4id.ext.ResourceLocation
import dev.doctorm4id.m4id.registration.M4idAutoRegistrar
import dev.doctorm4id.m4id.registration.M4idRegistrar
import dev.doctorm4id.m4id.ext.copyBlockProperties
import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.content.block.BloomingCystBlock
import dev.doctorm4id.rot.content.block.RotVeinBlock
import dev.doctorm4id.rot.content.block.RottedFloraBlock
import dev.doctorm4id.rot.content.block.RadiationGasBlock
import dev.doctorm4id.rot.content.block.RottedBlock
import dev.doctorm4id.rot.content.block.WoodenStandBlock
import dev.doctorm4id.rot.content.block.entity.WoodenStandBlockEntity
import dev.doctorm4id.rot.content.effect.RadiationEffect
import dev.doctorm4id.rot.content.item.ChunkWand
import dev.doctorm4id.rot.content.item.CursorWand
import dev.doctorm4id.rot.content.item.InfestWand
import dev.doctorm4id.rot.content.item.RotificationWand
import dev.doctorm4id.rot.content.item.VineWand
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.tags.TagKey
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.FenceBlock
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.WallBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction

object ModContent : M4idAutoRegistrar {
	// Items
	val CURSOR_WAND_ITEM by "cursor_wand" forItem { CursorWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

	val INFEST_WAND_ITEM by "infest_wand" forItem { InfestWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

	val CHUNK_WAND_ITEM by "chunk_wand" forItem { ChunkWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

	val VINW_WAND_ITEM by "vine_wand" forItem { VineWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

	val ROTIFICATION_WAND_ITEM by "rotification_wand" forItem { RotificationWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }
	//

	// Wooden Stands
	val OAK_STAND_BLOCK by "oak_stand" forBlock { WoodenStandBlock(BlockBehaviour.Properties.of()
		.sound(SoundType.WOOD)
		.strength(1.5f)
		.randomTicks()
		.noOcclusion()
		.forceSolidOn()
	) }
	val OAK_STAND_BLOCK_ITEM by "oak_stand" forItem { BlockItem(OAK_STAND_BLOCK, Item.Properties() ) }

	val CHERRY_STAND_BLOCK by "cherry_stand" forBlock { WoodenStandBlock(OAK_STAND_BLOCK.copyBlockProperties()) }
	val CHERRY_STAND_BLOCK_ITEM by "cherry_stand" forItem { BlockItem(CHERRY_STAND_BLOCK, Item.Properties() ) }

	val SPRUCE_STAND_BLOCK by "spruce_stand" forBlock { WoodenStandBlock(OAK_STAND_BLOCK.copyBlockProperties()) }
	val SPRUCE_STAND_BLOCK_ITEM by "spruce_stand" forItem { BlockItem(SPRUCE_STAND_BLOCK, Item.Properties() ) }

	val BIRCH_STAND_BLOCK by "birch_stand" forBlock { WoodenStandBlock(OAK_STAND_BLOCK.copyBlockProperties()) }
	val BIRCH_STAND_BLOCK_ITEM by "birch_stand" forItem { BlockItem(BIRCH_STAND_BLOCK, Item.Properties() ) }

	val WOODEN_STAND_BLOCK_ENTITY by "wooden_stand_entity".forRegistration(BuiltInRegistries.BLOCK_ENTITY_TYPE) {
		BlockEntityType.Builder.of(
			::WoodenStandBlockEntity,
			OAK_STAND_BLOCK,
			CHERRY_STAND_BLOCK,
			SPRUCE_STAND_BLOCK,
			BIRCH_STAND_BLOCK,
		).build(null)
	}
	//

	val BLOOMING_CYST_BLOCK by "blooming_cyst" forBlock { BloomingCystBlock(BlockBehaviour.Properties.of()
		.sound(SoundType.HONEY_BLOCK)
		.mapColor(MapColor.COLOR_YELLOW)
		.strength(1.0f)
		.randomTicks()
	) }
	val BLOOMING_CYST_ITEM by "blooming_cyst" forItem { BlockItem(BLOOMING_CYST_BLOCK, Item.Properties() ) }

	val ROTIFICATION_GAS by "rotification_gas" forBlock { RadiationGasBlock(BlockBehaviour.Properties.of()
		.sound(SoundType.HONEY_BLOCK)
		.mapColor(MapColor.COLOR_BLACK)
		.pushReaction(PushReaction.DESTROY)
		.strength(-1.0F, 3600000.0F)
		.noCollission()
		.noOcclusion()
		.randomTicks()
		.forceSolidOff()
	) }
	val ROTIFICATION_GAS_ITEM by "rotification_gas" forItem { BlockItem(ROTIFICATION_GAS, Item.Properties() ) }

	val ROTTED_BLOCK by "rotted_block" forBlock { RottedBlock(BlockBehaviour.Properties.of()
		.sound(SoundType.HONEY_BLOCK)
		.mapColor(MapColor.COLOR_BLACK)
		.strength(1.5f)
		.randomTicks()
	) }
	val ROTTED_BLOCK_ITEM by "rotted_block" forItem { BlockItem(ROTTED_BLOCK, Item.Properties() ) }

	val ROTTED_SLAB by "rotted_slab" forBlock { SlabBlock(ROTTED_BLOCK.copyBlockProperties()) }
	val ROTTED_SLAB_ITEM by "rotted_slab" forItem { BlockItem(ROTTED_SLAB, Item.Properties()) }

	val ROTTED_STAIR by "rotted_stair" forBlock { StairBlock(ROTTED_BLOCK.defaultBlockState(), ROTTED_BLOCK.copyBlockProperties()) }
	val ROTTED_STAIR_ITEM by "rotted_stair" forItem { BlockItem(ROTTED_STAIR, Item.Properties()) }

	val ROTTED_WALL by "rotted_wall" forBlock { WallBlock(ROTTED_BLOCK.copyBlockProperties()) }
	val ROTTED_WALL_ITEM by "rotted_wall" forItem { BlockItem(ROTTED_WALL, Item.Properties()) }

	val ROTTED_FENCE by "rotted_fence" forBlock { FenceBlock(ROTTED_BLOCK.copyBlockProperties()) }
	val ROTTED_FENCE_ITEM by "rotted_fence" forItem { BlockItem(ROTTED_FENCE, Item.Properties()) }

	val ROTTED_LEAVES by "rotted_leaves" forBlock { LeavesBlock(ROTTED_BLOCK.copyBlockProperties()
		.noOcclusion()
		.strength(0.2f)
	) }
	val ROTTED_LEAVES_ITEM by "rotted_leaves" forItem { BlockItem(ROTTED_LEAVES, Item.Properties()) }

	val ROTTED_GRASS by "rotted_grass" forBlock { RottedFloraBlock(ROTTED_BLOCK.copyBlockProperties()
		.noCollission()
		.offsetType(BlockBehaviour.OffsetType.XYZ)
		.instabreak()
		.randomTicks()
	) }
	val ROTTED_GRASS_ITEM by "rotted_grass" forItem { BlockItem(ROTTED_GRASS, Item.Properties()) }

	val NULL_CYAN by "null_cyan" forBlock { Block(BlockBehaviour.Properties.of() ) }

	val ROTTED_VEIN by "rotted_vein" forBlock { RotVeinBlock(BlockBehaviour.Properties.of()
		.noCollission()
		.instabreak()
		.sound(SoundType.SCULK_VEIN)
		.randomTicks()
		.mapColor(MapColor.COLOR_BLACK)
	) }
	val ROTTED_VEIN_ITEM by "rotted_vein" forItem { BlockItem(ROTTED_VEIN, Item.Properties()) }


	val RADIATION_EFFECT by "radiation" forEffect { RadiationEffect() }
	val RADIATION_HOLDER: Holder<MobEffect>
		get() = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(RADIATION_EFFECT)


	val ROT_TAB = M4idRegistrar.register(
		this,
		BuiltInRegistries.CREATIVE_MODE_TAB,
		"rot",
		lazy {
			CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.title(Component.translatable("itemGroup.rot"))
				.icon { ItemStack(BLOOMING_CYST_ITEM) }
				.displayItems { _, output ->
					output.accept(CURSOR_WAND_ITEM)
					output.accept(INFEST_WAND_ITEM)
					output.accept(CHUNK_WAND_ITEM)
					output.accept(VINW_WAND_ITEM)
					output.accept(ROTIFICATION_WAND_ITEM)

					output.accept(BLOOMING_CYST_ITEM)
					output.accept(ROTTED_BLOCK_ITEM)
					output.accept(ROTTED_SLAB_ITEM)
					output.accept(ROTTED_STAIR_ITEM)
					output.accept(ROTTED_WALL_ITEM)
					output.accept(ROTTED_FENCE_ITEM)
					output.accept(ROTTED_LEAVES_ITEM)
					output.accept(ROTTED_GRASS_ITEM)
					output.accept(ROTTED_VEIN_ITEM)

					output.accept(ROTIFICATION_GAS_ITEM)
					output.accept(OAK_STAND_BLOCK_ITEM)
					output.accept(CHERRY_STAND_BLOCK_ITEM)
					output.accept(SPRUCE_STAND_BLOCK_ITEM)
					output.accept(BIRCH_STAND_BLOCK_ITEM)
				}
				.build()
		}
	)

	override fun getId(): String = TheRot.MOD_ID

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