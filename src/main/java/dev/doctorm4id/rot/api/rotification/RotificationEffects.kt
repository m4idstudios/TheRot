package dev.doctorm4id.rot.api.rotification

import dev.doctorm4id.rot.api.TheRotAPI
import dev.doctorm4id.rot.systems.rotification.effect.GrassEffect
import dev.doctorm4id.rot.systems.rotification.effect.SpreadEffect

class RotificationEffects {
    fun init() {
        TheRotAPI.registerEffect(::SpreadEffect)
        TheRotAPI.registerEffect(::GrassEffect)
    }
}