package dev.doctorm4id.rot.content.rot

import dev.doctorm4id.m4id.ext.copyBlockProperties
import dev.doctorm4id.m4id.registration.M4idAutoRegistrar
import dev.doctorm4id.rot.TheRot
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.FenceBlock
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.WallBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction

object RotRegistration : M4idAutoRegistrar {
    override fun getId(): String = TheRot.MOD_ID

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
}