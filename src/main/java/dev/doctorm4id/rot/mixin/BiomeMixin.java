package dev.doctorm4id.rot.mixin;

import dev.doctorm4id.rot.TheRot;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class BiomeMixin {
/*    @Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
    private void rot$grassColor(double x, double z, CallbackInfoReturnable<Integer> cir) {
        //cir.setReturnValue(0x000000);
    }*/

/*    @Unique
    private static int rot$blend(int from, int to, float t) {
        int r = (int) (((from >> 16) & 0xFF) + ((((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t));
        int g = (int) (((from >> 8) & 0xFF) + ((((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t));
        int b = (int) ((from & 0xFF) + (((to & 0xFF) - (from & 0xFF)) * t));
        return (r << 16) | (g << 8) | b;
    }*/
}