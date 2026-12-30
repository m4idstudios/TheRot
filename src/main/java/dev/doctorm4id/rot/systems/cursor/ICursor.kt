package dev.doctorm4id.rot.systems.cursor

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import java.util.UUID

interface ICursor {
	fun tick()

	fun getID(): UUID

	fun getWorld(): Level
	fun getPos(): BlockPos?
	fun moveTo(x: Int, y: Int, z: Int)

	fun setState(state: VirtualCursor.State)

	fun isExpired(): Boolean
	fun setExpired()
}