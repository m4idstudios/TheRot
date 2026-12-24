package dev.doctorm4id.rot.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.doctorm4id.rot.TheRotConfig;
import dev.doctorm4id.rot.content.ModContent;
import dev.doctorm4id.rot.systems.rotification.RotificationDebugRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
    @Shadow private boolean renderChunkborder;
    @Unique private final RotificationDebugRenderer rot$cellRenderer = new RotificationDebugRenderer();

    @Inject(method = "render", at = @At("TAIL"))
    private void rot$renderCells(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, double camX, double camY, double camZ, CallbackInfo ci) {

        if (TheRotConfig.INSTANCE.getDebug()) {
            rot$cellRenderer.render(poseStack, bufferSource, camX, camY, camZ);
        }

/*        assert Minecraft.getInstance().player != null;
        if (Minecraft.getInstance().player.getInventory().contains(ModContent.INSTANCE.getROTIFICATION_WAND_ITEM().getDefaultInstance())) {
            rot$cellRenderer.render(poseStack, bufferSource, camX, camY, camZ);
        }*/

        //rot$cellRenderer.render(poseStack, bufferSource, camX, camY, camZ);

/*        if (this.renderChunkborder && !Minecraft.getInstance().showOnlyReducedInfo()) {
            rot$cellRenderer.render(poseStack, bufferSource, camX, camY, camZ);
        }*/
    }
}
