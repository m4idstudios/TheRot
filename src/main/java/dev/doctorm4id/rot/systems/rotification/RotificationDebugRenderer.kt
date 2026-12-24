package dev.doctorm4id.rot.systems.rotification

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import it.unimi.dsi.fastutil.longs.Long2FloatMaps
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.client.renderer.debug.DebugRenderer.renderFloatingText
import net.minecraft.client.renderer.debug.DebugRenderer.renderFilledBox
import net.minecraft.core.BlockPos
import kotlin.math.floor

class RotificationDebugRenderer : DebugRenderer.SimpleDebugRenderer {
    override fun render(poseStack: PoseStack, buffers: MultiBufferSource, camX: Double, camY: Double, camZ: Double) {
        //val consumer = buffers.getBuffer(RenderType.lines())

        val pcx = floor(camX).toInt() shr 3
        val pcy = floor(camY).toInt() shr 3
        val pcz = floor(camZ).toInt() shr 3
        box(poseStack, buffers.getBuffer(RenderType.lines()), pcx, pcy, pcz, camX, camY, camZ, 0.4f, 1f, 1f)
        renderFloatingText(poseStack, buffers,
            "cell $pcx,$pcy,$pcz  |  rot ${"%.3f".format(RotificationView.cellLevel(pcx, pcy, pcz))}  (smoothed ${"%.3f".format(RotificationView.sample(camX, camY, camZ))})",
            pcx * 8.0 + 4.0, pcy * 8.0 + 4.5, pcz * 8.0 + 4.0, 0x66FFFF.toInt())
/*        renderFloatingText(poseStack, buffers,
            "${grade(RotificationView.cellLevel(pcx, pcy, pcz))} Rotification Level",
            pcx * 8.0 + 4.0, pcy * 8.0 + 3.0, pcz * 8.0 + 4.0, 0x66FFFF.toInt())*/

        //renderFilledBox(poseStack, buffers, BlockPos(1,1,1), BlockPos(3,3,3), 0.4f, 1f, 1f, .4f)

        val rangeSq = RANGE * RANGE
        val it = Long2FloatMaps.fastIterator(RotificationView.snapshot())
        while (it.hasNext()) {
            val e = it.next()
            val cx = BlockPos.getX(e.longKey)
            val cy = BlockPos.getY(e.longKey)
            val cz = BlockPos.getZ(e.longKey)

            val dx = cx * 8.0 + 4.0 - camX
            val dy = cy * 8.0 + 4.0 - camY
            val dz = cz * 8.0 + 4.0 - camZ

            val bp1 = BlockPos((cx * 8.0 + 7.0).toInt(),(cy * 8.0 + 7.0).toInt(),(cz * 8.0 + 7.0).toInt())
            val bp2 = BlockPos((cx * 8.0).toInt(),(cy * 8.0).toInt(),(cz * 8.0).toInt())

            if (dx * dx + dy * dy + dz * dz > rangeSq) continue

            val t = (e.floatValue / RotLevel.HOTSPOT).coerceIn(0f, 1f)
            //box(poseStack, buffers.getBuffer(RenderType.lines()), cx, cy, cz, camX, camY, camZ, 1f, 1f - t, 0f)
            //text(poseStack, buffers, cx, cy, cz, camX, camY, camZ)

            //renderFloatingText(poseStack, buffers, "hi", tx,ty,tz,0xFFFFFFFF.toInt())

            if (dx * dx + dy * dy + dz * dz <= RANGE * RANGE) {
                renderFloatingText(poseStack, buffers, "%.3f".format(e.floatValue),
                    cx * 8.0 + 4.0, cy * 8.0 + 4.0, cz * 8.0 + 4.0, 0xFFFFFFFF.toInt(), .08f)
                renderFloatingText(poseStack, buffers, "- ${grade(e.floatValue).toString()} -",
                    cx * 8.0 + 4.0, cy * 8.0 + 3.3, cz * 8.0 + 4.0, 0xFFFFFFFF.toInt())

                //renderFilledBox(poseStack, buffers, bp1, bp2, 1f, 1f, 1f - debug(e.floatValue), debug(e.floatValue) / 2f)

                box(poseStack, buffers.getBuffer(RenderType.lines()), cx, cy, cz, camX, camY, camZ, 1f, 1f, 1f - debug(e.floatValue))
            }
        }
    }

    private fun box(pose: PoseStack, consumer: VertexConsumer, cx: Int, cy: Int, cz: Int, camX: Double, camY: Double, camZ: Double, r: Float, g: Float, b: Float) {
        val x = cx * 8.0 - camX
        val y = cy * 8.0 - camY
        val z = cz * 8.0 - camZ
        LevelRenderer.renderLineBox(pose, consumer, x, y, z, x + 8.0, y + 8.0, z + 8.0, r, g, b, 1f)
    }

    private companion object {
        const val RANGE = 128.0
    }
}