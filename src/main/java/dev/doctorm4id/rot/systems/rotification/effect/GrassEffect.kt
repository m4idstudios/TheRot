package dev.doctorm4id.rot.systems.rotification.effect

import dev.doctorm4id.rot.api.rotification.IRotificationEffect
import dev.doctorm4id.rot.content.ModContent
import dev.doctorm4id.rot.systems.rotification.RotLevel
import dev.doctorm4id.rot.systems.rotification.RotificationField
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.GrassBlock

class GrassEffect : IRotificationEffect {
    override fun getName(): ResourceLocation? = ResourceLocation.fromNamespaceAndPath("rot", "grass")

    override fun tick(level: ServerLevel, field: RotificationField, cell: Long, lvl: Float, now: Long) {
        if (lvl < RotLevel.MODERATE) return

        val chance = (lvl / RotLevel.HOTSPOT).coerceIn(0.15f, 1f)
        if (level.random.nextFloat() > chance) return

        val x = (BlockPos.getX(cell) shl 3) + level.random.nextInt(10 + (lvl / RotLevel.MODERATE).toInt())
        val z = (BlockPos.getZ(cell) shl 3) + level.random.nextInt(10 + (lvl / RotLevel.MODERATE).toInt())
        val top = (BlockPos.getY(cell) shl 3) + 9 + (lvl / RotLevel.MODERATE).toInt()

        val pos = BlockPos.MutableBlockPos(x, top, z)
        if (!level.hasChunkAt(pos)) return

        repeat(10) {
            if (level.getBlockState(pos).block is GrassBlock) {
                level.setBlockAndUpdate(pos.immutable(), Blocks.COARSE_DIRT.defaultBlockState())
            }
            if (level.getBlockState(pos).block is BushBlock) {
                level.setBlockAndUpdate(pos.immutable(), Blocks.AIR.defaultBlockState())
            }

            pos.move(Direction.DOWN)
        }
    }
}