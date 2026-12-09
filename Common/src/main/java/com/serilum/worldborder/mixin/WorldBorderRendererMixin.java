package com.serilum.worldborder.mixin;

import com.natamus.collective.objects.IdBounds;
import com.serilum.worldborder.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorldBorderRenderer.class, priority = 1001)
public class WorldBorderRendererMixin {
	@Inject(method = "extract(Lnet/minecraft/world/level/border/WorldBorder;FLnet/minecraft/world/phys/Vec3;DLnet/minecraft/client/renderer/state/level/WorldBorderRenderState;)V", at = @At(value = "RETURN"))
	public void extract(WorldBorder border, float deltaPartialTick, Vec3 cameraPos, double renderDistance, WorldBorderRenderState state, CallbackInfo ci) {
		ClientLevel clientLevel = Minecraft.getInstance().level;
		IdBounds visibleBorder = Util.getVisibleBorder(clientLevel);
		if (visibleBorder == null) {
			return;
		}

		state.minX = Util.getLowerWall(state.minX, visibleBorder.minX, visibleBorder.maxX);
		state.maxX = Util.getUpperWall(state.maxX, visibleBorder.minX, visibleBorder.maxX);
		state.minZ = Util.getLowerWall(state.minZ, visibleBorder.minZ, visibleBorder.maxZ);
		state.maxZ = Util.getUpperWall(state.maxZ, visibleBorder.minZ, visibleBorder.maxZ);

		double distanceToWalls = Math.min(Util.getDistanceToWall(cameraPos.x, state.minX, state.maxX), Util.getDistanceToWall(cameraPos.z, state.minZ, state.maxZ));
		double borderAlpha = Util.getBorderAlpha(distanceToWalls, renderDistance);
		if (borderAlpha > state.alpha) {
			state.alpha = borderAlpha;
			state.tint = Util.getBorderColour(clientLevel.dimension().identifier().toString());
		}
	}
}
