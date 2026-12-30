package dev.doctorm4id.rot.api.rotification

import dev.doctorm4id.rot.systems.rotification.data.RotificationField
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel

interface IRotificationEffect {
    fun tick(level: ServerLevel, field: RotificationField, cell: Long, lvl: Float, now: Long)

    fun getName(): ResourceLocation?
}