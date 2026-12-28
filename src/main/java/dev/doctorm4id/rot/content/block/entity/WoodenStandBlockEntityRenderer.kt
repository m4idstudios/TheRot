package dev.doctorm4id.rot.content.block.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import dev.doctorm4id.rot.content.block.WoodenStandBlock
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.level.block.entity.BlockEntity

class WoodenStandBlockEntityRenderer(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<BlockEntity> {
    override fun render(blockEntity: BlockEntity, partialTick: Float, poseStack: PoseStack, bufferSource: MultiBufferSource, packedLight: Int, packedOverlay: Int) {
        val level = Minecraft.getInstance().level ?: return
        val stand = level.getBlockEntity(blockEntity.blockPos) as? WoodenStandBlockEntity ?: return
        if (stand.isRemoved) return
        val stack = stand.stack
        if (stack.isEmpty || stand.blockState.getValue(WoodenStandBlock.TALL)) return

        val item = stack.item
        val isBlockItem = item is BlockItem && item.block.defaultBlockState().isSolid

        val scale = 0.5f

        poseStack.pushPose()
        poseStack.translate(0.5, 13.0 / 16.0, 0.5)
        poseStack.scale(scale, scale, scale)
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f))
        Minecraft.getInstance().itemRenderer.renderStatic(
            stack,
            ItemDisplayContext.FIXED,
            packedLight,
            packedOverlay,
            poseStack,
            bufferSource,
            level,
            0
        )
        poseStack.popPose()
    }
}
