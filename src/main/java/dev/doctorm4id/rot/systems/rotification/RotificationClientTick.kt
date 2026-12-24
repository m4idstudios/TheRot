package dev.doctorm4id.rot.systems.rotification

import dev.doctorm4id.rot.TheRotClient
import it.unimi.dsi.fastutil.longs.Long2FloatMaps
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes

object RotificationClientTick {
    private const val PARTICLE_RANGE = 48.0
    private const val MAX_PARTICLES_PER_TICK = 64
    private const val PER_CELL_CHANCE = 0.5f

    fun tick(mc: Minecraft) {
        val player = mc.player
        val level = mc.level
        if (player == null || level == null || mc.isPaused) return

        val eye = player.eyePosition
        TheRotClient.setTarget(RotificationView.sample(eye.x, eye.y, eye.z) / RotLevel.HIGH)

        val cells = RotificationView.snapshot()
        if (cells.isEmpty()) return

        val rnd = level.random
        val rangeSq = PARTICLE_RANGE * PARTICLE_RANGE
        var budget = MAX_PARTICLES_PER_TICK
        val it = Long2FloatMaps.fastIterator(cells)
        while (it.hasNext() && budget > 0) {
            val e = it.next()
            val lvl = e.floatValue
            if (lvl <= RotLevel.CLEAN) continue

            val bx = BlockPos.getX(e.longKey) * 8.0
            val by = BlockPos.getY(e.longKey) * 8.0
            val bz = BlockPos.getZ(e.longKey) * 8.0
            val dx = bx + 4.0 - player.x
            val dy = by + 4.0 - player.y
            val dz = bz + 4.0 - player.z
            if (dx * dx + dy * dy + dz * dz > rangeSq) continue

            val chance = (lvl / RotLevel.HIGH).coerceIn(0.1f, 2.0f) * PER_CELL_CHANCE
            if (rnd.nextFloat() >= chance) continue

            val px = bx + rnd.nextDouble() * 8.0
            val py = by + rnd.nextDouble() * 8.0
            val pz = bz + rnd.nextDouble() * 8.0

            val type = if (rnd.nextInt(12) == 0) ParticleTypes.CLOUD else ParticleTypes.ASH

            level.addParticle(ParticleTypes.ASH, px, py, pz, 0.0, 0.0, 0.0)
            budget--
        }
    }
}