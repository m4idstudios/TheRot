package dev.doctorm4id.rot.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class SkyColorMixin {
/*
    @Unique
    private static float fogRed;
    @Unique
    private static float fogGreen;
    @Unique
    private static float fogBlue;

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void rot$modifySkyColor(Vec3 vec3, float f, CallbackInfoReturnable<Vec3> cir) {
        float strength = RotificationClient.INSTANCE.strength();
        Vec3 og = cir.getReturnValue();
        if (strength <= 0.0F) return;

        fogRed = Mth.lerp(strength, fogRed, Fog.RED);
        fogGreen = Mth.lerp(strength, fogGreen, Fog.GREEN);
        fogBlue = Mth.lerp(strength, fogBlue, Fog.BLUE);

        Vec3 newColor = og.subtract(new Vec3(fogRed, fogGreen, fogBlue));
        cir.setReturnValue(newColor);
    }*/
}