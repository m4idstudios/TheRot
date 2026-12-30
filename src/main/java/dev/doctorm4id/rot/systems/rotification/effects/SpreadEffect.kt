package dev.doctorm4id.rot.systems.rotification.effects

import dev.doctorm4id.rot.api.rotification.IRotificationEffect
import dev.doctorm4id.rot.systems.rotification.RotLevel
import dev.doctorm4id.rot.systems.rotification.data.RotificationField
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel

class SpreadEffect : IRotificationEffect {
    override fun getName(): ResourceLocation? = ResourceLocation.fromNamespaceAndPath("rot", "spread")

    override fun tick(level: ServerLevel, field: RotificationField, cell: Long, lvl: Float, now: Long) {
        if (lvl < RotLevel.MODERATE) return

        val out = lvl * 0.01f
        val each = out / 6f
        val x = BlockPos.getX(cell)
        val y = BlockPos.getY(cell)
        val z = BlockPos.getZ(cell)
        for (dir in Direction.entries) {
            field.add(BlockPos.asLong(x + dir.stepX, y + dir.stepY, z + dir.stepZ), each, now)
        }
        field.setLevel(cell, lvl - out, now)
    }
}