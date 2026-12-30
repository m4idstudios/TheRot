package dev.doctorm4id.rot.content.magic

import dev.doctorm4id.rot.content.ModRegistrations
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

class WoodenStandBlockEntity(blockPos: BlockPos, blockState: BlockState) : BlockEntity(ModRegistrations.Magic.WOODEN_STAND_BLOCK_ENTITY, blockPos, blockState) {
    var stack: ItemStack = ItemStack.EMPTY
    private set

    fun setStack(stack: ItemStack) {
        this.stack = stack.copy()
        setChanged()
        val level = level ?: return
        val state = level.getBlockState(blockPos)
        level.sendBlockUpdated(blockPos, state, state, Block.UPDATE_ALL)
    }

    override fun getUpdateTag(provider: HolderLookup.Provider): CompoundTag {
        val tag = CompoundTag()
        this.saveAdditional(tag, provider)
        return tag
    }

    override fun getUpdatePacket(): Packet<ClientGamePacketListener?>? {
        return ClientboundBlockEntityDataPacket.create(this, BlockEntity::getUpdateTag)
    }

    override fun saveAdditional(tag: CompoundTag, provider: HolderLookup.Provider) {
        super.saveAdditional(tag, provider)
        tag.putBoolean("has_stack", !stack.isEmpty)
        if (!stack.isEmpty) tag.put("stack", stack.save(provider))
    }

    override fun loadAdditional(tag: CompoundTag, provider: HolderLookup.Provider) {
        super.loadAdditional(tag, provider)
        stack = if (tag.contains("has_stack") && !tag.getBoolean("has_stack")) {
            ItemStack.EMPTY
        } else {
            ItemStack.parse(provider, tag.getCompound("stack")).orElse(ItemStack.EMPTY)
        }
    }
}