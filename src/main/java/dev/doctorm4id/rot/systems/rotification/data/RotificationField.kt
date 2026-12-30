package dev.doctorm4id.rot.systems.rotification.data

import dev.doctorm4id.rot.systems.rotification.RotLevel
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.saveddata.SavedData
import kotlin.math.ln

class RotificationField : SavedData() {
    private val levels = Long2FloatOpenHashMap()
    private val stamps = Long2LongOpenHashMap()
    val active = LongOpenHashSet()
    var passIndex = 0

    /*	fun levelAt(cell: Long, now: Long): Float {
            if (!levels.containsKey(cell)) return 0f
            val dt = (now - stamps.get(cell)).coerceAtLeast(0L)
            return (levels.get(cell) * exp(-DECAY_PER_TICK * dt)).toFloat()
        }*/

    fun levelAt(cell: Long, now: Long): Float {
        return if (levels.containsKey(cell)) levels.get(cell) else 0f
    }

    fun setLevel(cell: Long, value: Float, now: Long) {
        if (value < EPSILON) {
            levels.remove(cell)
            stamps.remove(cell)
            active.remove(cell)
        } else {
            levels.put(cell, value)
            stamps.put(cell, now)
            if (value >= RotLevel.LOW) active.add(cell) else active.remove(cell)
        }
        setDirty()
    }

    fun add(cell: Long, amount: Float, now: Long) = setLevel(cell, levelAt(cell, now) + amount, now)

    fun cells(): LongArray = levels.keys.toLongArray()

    override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
        val keys = levels.keys.toLongArray()
        val values = IntArray(keys.size) { levels.get(keys[it]).toRawBits() }
        val times = LongArray(keys.size) { stamps.get(keys[it]) }
        tag.putLongArray("cells", keys)
        tag.putIntArray("levels", values)
        tag.putLongArray("stamps", times)
        return tag
    }

    companion object {
        const val HALF_LIFE_TICKS = 72_000.0
        private val DECAY_PER_TICK = ln(2.0) / HALF_LIFE_TICKS
        private const val EPSILON = 0.05f

        fun cellOf(pos: BlockPos): Long = BlockPos.asLong(pos.x shr 3, pos.y shr 3, pos.z shr 3)

        private fun load(tag: CompoundTag, registries: HolderLookup.Provider): RotificationField {
            val field = RotificationField()
            val keys = tag.getLongArray("cells")
            val values = tag.getIntArray("levels")
            val times = tag.getLongArray("stamps")
            for (i in keys.indices) {
                val v = Float.fromBits(values[i])
                field.levels.put(keys[i], v)
                field.stamps.put(keys[i], times[i])
                if (v >= RotLevel.LOW) field.active.add(keys[i])
            }
            return field
        }

        private val FACTORY = Factory(::RotificationField, ::load, null)

        fun get(level: ServerLevel): RotificationField =
            level.dataStorage.computeIfAbsent(FACTORY, "rot_rotification")
    }
}