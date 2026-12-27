package dev.doctorm4id.rot.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.doctorm4id.rot.TheRotClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogMixin {
	@Unique private static final float rot$fogRed = 0.2f;
	@Unique private static final float rot$fogGreen = 0.2f;
	@Unique private static final float rot$fogBlue = 0.2f;

	@Unique private static final float rot$fogStart = 0.0f;
	@Unique private static final float rot$fogEnd = 32.0f;

	@Shadow private static float fogRed;
	@Shadow private static float fogGreen;
	@Shadow private static float fogBlue;

	@Unique private static float rot$strength = 0.0F;

	@Inject(method = "setupColor", at = @At("TAIL"))
	private static void rot$applyFogColor(Camera camera, float partialTicks, ClientLevel level, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
		rot$strength = TheRotClient.INSTANCE.strength();
		if (rot$strength <= 0.0F) return;

		fogRed = Mth.lerp(rot$strength, fogRed, rot$fogRed);
		fogGreen = Mth.lerp(rot$strength, fogGreen, rot$fogGreen);
		fogBlue = Mth.lerp(rot$strength, fogBlue, rot$fogBlue);
		RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
	}

	@Inject(method = "setupFog", at = @At("TAIL"))
	private static void rot$applyFogDistance(Camera camera, FogRenderer.FogMode fogMode, float farPlaneDistance, boolean shouldCreateFog, float partialTick, CallbackInfo ci) {
		if (rot$strength <= 0.0F) return;

		RenderSystem.setShaderFogStart(Mth.lerp(rot$strength, RenderSystem.getShaderFogStart(), rot$fogStart));
		RenderSystem.setShaderFogEnd(Mth.lerp(rot$strength, RenderSystem.getShaderFogEnd(), rot$fogEnd));
	}
}