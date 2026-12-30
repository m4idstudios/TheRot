package dev.doctorm4id.rot.content.chalk

import com.mojang.serialization.MapCodec
import net.minecraft.world.level.block.MultifaceBlock
import net.minecraft.world.level.block.MultifaceSpreader

class ChalkBlock(properties : Properties) : MultifaceBlock(properties) {
    private val spreader = MultifaceSpreader(this)

    override fun codec(): MapCodec<out MultifaceBlock?>? {
        return simpleCodec(::ChalkBlock)
    }

    override fun getSpreader(): MultifaceSpreader = spreader
}