package com.serilum.worldborder.events;

import com.serilum.collective.functions.MessageFunctions;
import com.serilum.collective.objects.IdBounds;
import com.serilum.worldborder.config.ConfigHandler;
import com.serilum.worldborder.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;

public class BorderEvent {
	private static final HashMap<String, BlockPos> lastPlayerPos = new HashMap<>();

	public static void onPlayerTick(ServerLevel serverLevel, ServerPlayer player) {
		if (player.tickCount % 20 != 0) {
			return;
		}

		IdBounds border = Util.getDimensionBorder(serverLevel.dimension().identifier().toString());
		if (border == null) {
			return;
		}

		BlockPos playerPos = player.blockPosition();
		boolean shouldLoop = ConfigHandler.shouldLoopToOppositeBorder;
		int distanceTeleportedBack = ConfigHandler.distanceTeleportedBack;

		int x = playerPos.getX();
		int z = playerPos.getZ();
		int newX = Util.getCoordinateInside(x, border.minX, border.maxX, distanceTeleportedBack, shouldLoop);
		int newZ = Util.getCoordinateInside(z, border.minZ, border.maxZ, distanceTeleportedBack, shouldLoop);

		if (newX != x || newZ != z) {
			BlockPos teleportPos = Util.getTeleportPos(serverLevel, border, newX, newZ, playerPos.getY());
			Util.teleportInside(serverLevel, player, teleportPos);

			boolean looped = shouldLoop && (Util.loopsAround(x, border.minX, border.maxX) || Util.loopsAround(z, border.minZ, border.maxZ));
			if (looped) {
				MessageFunctions.sendTranslatableMessage(player, "collective.worldborder.message.loop", ChatFormatting.DARK_GREEN);
			}
			else {
				MessageFunctions.sendTranslatableMessage(player, "collective.worldborder.message.hit", ChatFormatting.RED);
			}
			return;
		}

		boolean isNearX = Util.isNearBorder(x, border.minX, border.maxX, distanceTeleportedBack);
		boolean isNearZ = Util.isNearBorder(z, border.minZ, border.maxZ, distanceTeleportedBack);
		if (!isNearX && !isNearZ) {
			return;
		}

		String playerName = player.getName().getString();
		BlockPos lastPos = playerPos.immutable();
		if (lastPlayerPos.containsKey(playerName)) {
			lastPos = lastPlayerPos.get(playerName);
		}

		lastPlayerPos.put(playerName, playerPos.immutable());
		if (lastPos.equals(playerPos)) {
			return;
		}

		MessageFunctions.sendTranslatableMessage(player, "collective.worldborder.message.near", ChatFormatting.YELLOW);
	}
}
