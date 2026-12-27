package dev.doctorm4id.rot.mixin;

import dev.doctorm4id.rot.TheRotClient;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class SkyColorMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void rot$modifySkyColor(CallbackInfoReturnable<Integer> cir) {
        float strength = TheRotClient.INSTANCE.strength();
        if (strength <= 0.0F) return;

        int color = cir.getReturnValue();
        int targetColor = 0x222222;

        int r = (int) Mth.lerp((strength/2), (color >> 16) & 0xFF, (targetColor >> 16) & 0xFF);
        int g = (int) Mth.lerp((strength/2), (color >> 8) & 0xFF, (targetColor >> 8) & 0xFF);
        int b = (int) Mth.lerp((strength/2), color & 0xFF, targetColor & 0xFF);

        color = (r << 16) | (g << 8) | b;

        cir.setReturnValue(color);
    }
}