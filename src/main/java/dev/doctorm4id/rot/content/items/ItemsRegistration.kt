package dev.doctorm4id.rot.content.items

import dev.doctorm4id.m4id.registration.M4idAutoRegistrar
import dev.doctorm4id.rot.TheRot
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity

object ItemsRegistration : M4idAutoRegistrar {
    override fun getId(): String = TheRot.MOD_ID

    val CURSOR_WAND_ITEM by "cursor_wand" forItem { CursorWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

    val INFEST_WAND_ITEM by "infest_wand" forItem { InfestWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

    val CHUNK_WAND_ITEM by "chunk_wand" forItem { ChunkWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

    val VINW_WAND_ITEM by "vine_wand" forItem { VineWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }

    val ROTIFICATION_WAND_ITEM by "rotification_wand" forItem { RotificationWand(Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant() ) }
}