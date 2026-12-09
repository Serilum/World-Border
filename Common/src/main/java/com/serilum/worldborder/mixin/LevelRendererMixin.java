package com.serilum.worldborder.mixin;

import com.serilum.worldborder.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.border.BorderStatus;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = LevelRenderer.class, priority = 1001)
public class LevelRendererMixin {
	@Redirect(method = "renderWorldBorder(Lnet/minecraft/client/Camera;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/WorldBorder;getMinX()D"))
	public double renderWorldBorder_getMinX(WorldBorder worldBorder) {
		return Util.getVisibleMinX(worldBorder, Minecraft.getInstance().level);
	}

	@Redirect(method = "renderWorldBorder(Lnet/minecraft/client/Camera;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/WorldBorder;getMaxX()D"))
	public double renderWorldBorder_getMaxX(WorldBorder worldBorder) {
		return Util.getVisibleMaxX(worldBorder, Minecraft.getInstance().level);
	}

	@Redirect(method = "renderWorldBorder(Lnet/minecraft/client/Camera;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/WorldBorder;getMinZ()D"))
	public double renderWorldBorder_getMinZ(WorldBorder worldBorder) {
		return Util.getVisibleMinZ(worldBorder, Minecraft.getInstance().level);
	}

	@Redirect(method = "renderWorldBorder(Lnet/minecraft/client/Camera;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/WorldBorder;getMaxZ()D"))
	public double renderWorldBorder_getMaxZ(WorldBorder worldBorder) {
		return Util.getVisibleMaxZ(worldBorder, Minecraft.getInstance().level);
	}

	@Redirect(method = "renderWorldBorder(Lnet/minecraft/client/Camera;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/BorderStatus;getColor()I"))
	public int renderWorldBorder_getColor(BorderStatus borderStatus) {
		return Util.getVisibleBorderColour(borderStatus, Minecraft.getInstance().level);
	}

	@Redirect(method = "renderWorldBorder(Lnet/minecraft/client/Camera;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/WorldBorder;getDistanceToBorder(DD)D"))
	public double renderWorldBorder_getDistanceToBorder(WorldBorder worldBorder, double x, double z) {
		return Util.getVisibleDistanceToBorder(worldBorder, Minecraft.getInstance().level, x, z);
	}
}
