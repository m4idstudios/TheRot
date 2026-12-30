package dev.doctorm4id.rot.api.rotification

import dev.doctorm4id.rot.api.TheRotAPI
import dev.doctorm4id.rot.systems.rotification.effects.GrassEffect
import dev.doctorm4id.rot.systems.rotification.effects.SpreadEffect

class RotificationEffects {
    fun init() {
        TheRotAPI.registerEffect(::SpreadEffect)
        TheRotAPI.registerEffect(::GrassEffect)
    }
}