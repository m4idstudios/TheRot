package dev.doctorm4id.rot.content.magic

import dev.doctorm4id.m4id.ext.copyBlockProperties
import dev.doctorm4id.m4id.registration.M4idAutoRegistrar
import dev.doctorm4id.rot.TheRot
import dev.doctorm4id.rot.content.chalk.ChalkBlock
import dev.doctorm4id.rot.content.chalk.ChalkItem
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockBehaviour

object MagicRegistration : M4idAutoRegistrar {
    override fun getId(): String = TheRot.MOD_ID

    val CHALK_BLOCK by "chalk" forBlock { ChalkBlock(BlockBehaviour.Properties.of()
        .noCollission()
    ) }
    val CHALK_ITEM by "chalk" forItem { ChalkItem(CHALK_BLOCK, Item.Properties().durability(64)) }

    val WOODEN_STAND_BLOCK_ENTITY by "wooden_stand_entity".forRegistration(BuiltInRegistries.BLOCK_ENTITY_TYPE) {
        BlockEntityType.Builder.of(
            ::WoodenStandBlockEntity,
            OAK_STAND_BLOCK,
            CHERRY_STAND_BLOCK,
        ).build(null)
    }

    val OAK_STAND_BLOCK by "oak_stand" forBlock { WoodenStandBlock(BlockBehaviour.Properties.of()
        .sound(SoundType.WOOD)
        .strength(2.0F)
        .randomTicks()
        .noOcclusion()
        .forceSolidOn()
    ) }
    val OAK_STAND_BLOCK_ITEM by "oak_stand" forItem { BlockItem(OAK_STAND_BLOCK, Item.Properties() ) }

    val CHERRY_STAND_BLOCK by "cherry_stand" forBlock { WoodenStandBlock(OAK_STAND_BLOCK.copyBlockProperties()) }
    val CHERRY_STAND_BLOCK_ITEM by "cherry_stand" forItem { BlockItem(CHERRY_STAND_BLOCK, Item.Properties() ) }
}