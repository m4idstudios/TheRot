package dev.doctorm4id.rot.api

import dev.doctorm4id.rot.api.rotification.IRotificationEffect
import net.minecraft.resources.ResourceLocation

object TheRotAPI {
    val ROTIFICATION_EFFECTS = mutableMapOf<ResourceLocation, () -> IRotificationEffect>()

    fun registerEffect(effect: () -> IRotificationEffect) {
        val instance = effect()
        ROTIFICATION_EFFECTS[instance.getName() as ResourceLocation] = effect
    }
}