package dev.doctorm4id.rot.systems.cursor

import dev.doctorm4id.rot.systems.cursor.cursors.VirtualSurfaceInfectorCursor
import dev.doctorm4id.rot.systems.cursor.cursors.VirtualVinesCursor
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel

object CursorManager {
	private val virtualCursor = VirtualCursorList()
	private var virtualCursorIndex = 0
	private var cleanCooldown = 0

	val list: List<ICursor> get() = virtualCursor.list

	fun createVirtualCursor(cursor: ICursor, pos: BlockPos): ICursor {
		cursor.moveTo(pos.x, pos.y, pos.z)
		addVirtualCursor(cursor)
		return cursor
	}

	@Deprecated("Use createVirtualCursor instead")
	fun createSurfaceInfectorVirtualCursor(level: ServerLevel, pos: BlockPos): VirtualSurfaceInfectorCursor {
		val cursor = VirtualSurfaceInfectorCursor(level)
		cursor.moveTo(pos.x, pos.y, pos.z)
		addVirtualCursor(cursor)
		return cursor
	}

	@Deprecated("Use createVirtualCursor instead")
	fun createVineVirtualCursor(level: ServerLevel, pos: BlockPos): VirtualVinesCursor {
		val cursor = VirtualVinesCursor(level)
		cursor.moveTo(pos.x, pos.y, pos.z)
		addVirtualCursor(cursor)
		return cursor
	}

	fun addVirtualCursor(cursor: ICursor) {
		virtualCursor.insetCursor(cursor)
	}

	fun clear() {
		virtualCursor.clear()
		virtualCursorIndex = 0
		cleanCooldown = 0
	}

	fun tick() {
		if (virtualCursor.list.isEmpty()) return

		if (cleanCooldown-- <= 0) {
			virtualCursor.clean()
			cleanCooldown = 20
		}

		val maxCursors = 1128
		val cursors = virtualCursor.list
		val total = cursors.size
		if (total == 0) return
		val budget = minOf(total, maxCursors)

		repeat(budget) {
			val c = cursors.getOrNull((virtualCursorIndex + it) % total) ?: return@repeat
			if (!c.isExpired()) c.tick()
		}
		virtualCursorIndex = (virtualCursorIndex + budget) % total
	}
}

class VirtualCursorList {
	var list = ArrayList<ICursor>()
	val size: Int get() = list.size

	fun clear() {
		list.clear()
	}

	fun clean() {
		list.removeIf { it.isExpired() }
	}

	private fun ICursor.longId(): Long {
		val uuid = getID()
		return uuid.leastSignificantBits
	}

	fun insetCursor(entity: ICursor) {
		val targetId = entity.longId()
		var index = list.binarySearch { it.longId().compareTo(targetId) }

		if (index < 0) {
			index = -index - 1
		} else {
			return
		}

		list.add(index, entity)
	}
}