package com.serilum.worldborder.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.natamus.collective.functions.BlockPosFunctions;
import com.natamus.collective.functions.ConfigFunctions;
import com.natamus.collective.functions.WorldFunctions;
import com.natamus.collective.objects.IdBounds;
import com.serilum.worldborder.config.ConfigHandler;
import com.serilum.worldborder.data.Variables;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.BorderStatus;
import net.minecraft.world.level.border.WorldBorder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class Util {
	public static IdBounds getDimensionBorder(String dimension) {
		String borders = ConfigHandler.borders;
		if (!borders.equals(Variables.parsedBorders)) {
			Variables.bordersPerDimension = ConfigFunctions.getIdBounds(borders);
			Variables.parsedBorders = borders;
		}

		return Variables.bordersPerDimension.get(dimension);
	}

	public static int getBorderColour(String dimension) {
		String borderColours = ConfigHandler.borderColours;
		if (!borderColours.equals(Variables.parsedBorderColours)) {
			Variables.borderColoursPerDimension = ConfigFunctions.getIdColours(borderColours);
			Variables.parsedBorderColours = borderColours;
		}

		return Variables.borderColoursPerDimension.getOrDefault(dimension, BorderStatus.STATIONARY.getColor());
	}

	public static IdBounds getVisibleBorder(Level level) {
		if (!ConfigHandler.showBorder || level == null) {
			return null;
		}

		return getDimensionBorder(level.dimension().location().toString());
	}

	public static int getVisibleBorderColour(BorderStatus borderStatus, Level level) {
		if (!ConfigHandler.showBorder || level == null) {
			return borderStatus.getColor();
		}

		String dimension = level.dimension().location().toString();
		if (getDimensionBorder(dimension) == null) {
			return borderStatus.getColor();
		}

		return getBorderColour(dimension);
	}

	public static double getVisibleMinX(WorldBorder worldBorder, Level level) {
		IdBounds visibleBorder = getVisibleBorder(level);
		if (visibleBorder == null) {
			return worldBorder.getMinX();
		}

		return getLowerWall(worldBorder.getMinX(), visibleBorder.minX, visibleBorder.maxX);
	}

	public static double getVisibleMaxX(WorldBorder worldBorder, Level level) {
		IdBounds visibleBorder = getVisibleBorder(level);
		if (visibleBorder == null) {
			return worldBorder.getMaxX();
		}

		return getUpperWall(worldBorder.getMaxX(), visibleBorder.minX, visibleBorder.maxX);
	}

	public static double getVisibleMinZ(WorldBorder worldBorder, Level level) {
		IdBounds visibleBorder = getVisibleBorder(level);
		if (visibleBorder == null) {
			return worldBorder.getMinZ();
		}

		return getLowerWall(worldBorder.getMinZ(), visibleBorder.minZ, visibleBorder.maxZ);
	}

	public static double getVisibleMaxZ(WorldBorder worldBorder, Level level) {
		IdBounds visibleBorder = getVisibleBorder(level);
		if (visibleBorder == null) {
			return worldBorder.getMaxZ();
		}

		return getUpperWall(worldBorder.getMaxZ(), visibleBorder.minZ, visibleBorder.maxZ);
	}

	public static double getVisibleDistanceToBorder(WorldBorder worldBorder, Level level, double x, double z) {
		double distanceOnX = getDistanceToWall(x, getVisibleMinX(worldBorder, level), getVisibleMaxX(worldBorder, level));
		double distanceOnZ = getDistanceToWall(z, getVisibleMinZ(worldBorder, level), getVisibleMaxZ(worldBorder, level));
		return Math.min(distanceOnX, distanceOnZ);
	}

	public static double getLowerWall(double worldBorderEdge, Integer negativeBorder, Integer positiveBorder) {
		if (negativeBorder == null || !hasRoomInside(negativeBorder, positiveBorder)) {
			return worldBorderEdge;
		}

		return Math.max(worldBorderEdge, negativeBorder + 1);
	}

	public static double getUpperWall(double worldBorderEdge, Integer negativeBorder, Integer positiveBorder) {
		if (positiveBorder == null || !hasRoomInside(negativeBorder, positiveBorder)) {
			return worldBorderEdge;
		}

		return Math.min(worldBorderEdge, positiveBorder);
	}

	public static double getDistanceToWall(double coordinate, double lowerWall, double upperWall) {
		return Math.max(0, Math.min(coordinate - lowerWall, upperWall - coordinate));
	}

	public static boolean isInside(int coordinate, Integer negativeBorder, Integer positiveBorder) {
		if (!hasRoomInside(negativeBorder, positiveBorder)) {
			return true;
		}

		boolean isAboveNegative = negativeBorder == null || coordinate > negativeBorder;
		boolean isBelowPositive = positiveBorder == null || coordinate < positiveBorder;
		return isAboveNegative && isBelowPositive;
	}

	public static boolean hasRoomInside(Integer negativeBorder, Integer positiveBorder) {
		if (negativeBorder == null || positiveBorder == null) {
			return true;
		}

		return positiveBorder - negativeBorder >= 2;
	}

	public static int getCoordinateInside(int coordinate, Integer negativeBorder, Integer positiveBorder, int distance, boolean shouldLoop) {
		if (!hasRoomInside(negativeBorder, positiveBorder)) {
			return coordinate;
		}

		int target = coordinate;
		if (negativeBorder != null && coordinate <= negativeBorder) {
			target = negativeBorder + distance;
			if (shouldLoop && positiveBorder != null) {
				target = positiveBorder - distance;
			}
		}
		else if (positiveBorder != null && coordinate >= positiveBorder) {
			target = positiveBorder - distance;
			if (shouldLoop && negativeBorder != null) {
				target = negativeBorder + distance;
			}
		}

		return keepInside(target, negativeBorder, positiveBorder);
	}

	public static int keepInside(int coordinate, Integer negativeBorder, Integer positiveBorder) {
		int insideCoordinate = coordinate;
		if (negativeBorder != null && insideCoordinate <= negativeBorder) {
			insideCoordinate = negativeBorder + 1;
		}
		if (positiveBorder != null && insideCoordinate >= positiveBorder) {
			insideCoordinate = positiveBorder - 1;
		}

		return insideCoordinate;
	}

	public static boolean loopsAround(int coordinate, Integer negativeBorder, Integer positiveBorder) {
		if (negativeBorder == null || positiveBorder == null || !hasRoomInside(negativeBorder, positiveBorder)) {
			return false;
		}

		return coordinate <= negativeBorder || coordinate >= positiveBorder;
	}

	public static boolean isNearBorder(int coordinate, Integer negativeBorder, Integer positiveBorder, int distance) {
		if (!hasRoomInside(negativeBorder, positiveBorder)) {
			return false;
		}

		boolean isNearNegative = negativeBorder != null && coordinate - negativeBorder < distance;
		boolean isNearPositive = positiveBorder != null && positiveBorder - coordinate < distance;
		return isNearNegative || isNearPositive;
	}

	public static boolean addOldBorderSettings(JsonObject json) {
		if (json.has("borders") || !json.has("enableCustomOverworldBorder")) {
			return false;
		}

		List<String> borders = new ArrayList<>();
		for (String oldBorder : Arrays.asList(getOldBorder(json, "minecraft:overworld", "Overworld", true, 5000), getOldBorder(json, "minecraft:the_nether", "Nether", false, 625), getOldBorder(json, "minecraft:the_end", "End", true, 5000))) {
			if (oldBorder != null) {
				borders.add(oldBorder);
			}
		}

		json.addProperty("borders", String.join(",", borders));
		return true;
	}

	public static String getOldBorder(JsonObject json, String dimension, String name, boolean enabledByDefault, int defaultSize) {
		boolean enabled = getOldValue(json, "enableCustom" + name + "Border", String.valueOf(enabledByDefault)).equalsIgnoreCase("true");
		if (!enabled) {
			return null;
		}

		String prefix = name.toLowerCase(Locale.ROOT) + "Border";
		int negativeX = getOldNumber(json, prefix + "NegativeX", -defaultSize);
		int positiveX = getOldNumber(json, prefix + "PositiveX", defaultSize);
		int negativeZ = getOldNumber(json, prefix + "NegativeZ", -defaultSize);
		int positiveZ = getOldNumber(json, prefix + "PositiveZ", defaultSize);
		boolean hasRoomOnX = hasRoomInside(negativeX, positiveX);
		boolean hasRoomOnZ = hasRoomInside(negativeZ, positiveZ);

		return dimension + "=" + IdBounds.joinParts(List.of(getOldEdgeText(negativeX, hasRoomOnX), getOldEdgeText(negativeZ, hasRoomOnZ), getOldEdgeText(positiveX, hasRoomOnX), getOldEdgeText(positiveZ, hasRoomOnZ)));
	}

	public static String getOldEdgeText(int edge, boolean hasRoom) {
		if (!hasRoom) {
			return IdBounds.noLimit;
		}

		return String.valueOf(edge);
	}

	public static int getOldNumber(JsonObject json, String key, int defaultNumber) {
		String numberText = getOldValue(json, key, String.valueOf(defaultNumber));
		try {
			return (int) Double.parseDouble(numberText);
		}
		catch (NumberFormatException ignored) {
			return defaultNumber;
		}
	}

	public static String getOldValue(JsonObject json, String key, String defaultValue) {
		JsonElement jsonEntry = json.get(key);
		if (jsonEntry == null) {
			return defaultValue;
		}

		return ConfigFunctions.getValueString(ConfigFunctions.getEntryValue(jsonEntry));
	}

	public static void teleportInside(ServerLevel serverLevel, ServerPlayer player, BlockPos teleportPos) {
		BlockPos landingPos = teleportPos;
		if (WorldFunctions.isNether(serverLevel)) {
			makeNetherLandingSafe(serverLevel, landingPos);
		}

		if (landingPos.getY() < 0) {
			landingPos = landingPos.above();
		}

		Entity ride = player.getVehicle();
		if (ride != null) {
			ride.ejectPassengers();
			ride.teleportTo(landingPos.getX(), landingPos.getY(), landingPos.getZ());
		}

		player.teleportTo(landingPos.getX(), landingPos.getY(), landingPos.getZ());
	}

	public static void makeNetherLandingSafe(ServerLevel serverLevel, BlockPos landingPos) {
		for (BlockPos checkForLavaPos : BlockPos.betweenClosed(landingPos.getX() - 1, landingPos.getY() - 1, landingPos.getZ() - 1, landingPos.getX() + 1, landingPos.getY() + 1, landingPos.getZ() + 1)) {
			if (checkForLavaPos.getY() > landingPos.getY() - 1) {
				serverLevel.setBlockAndUpdate(checkForLavaPos, Blocks.AIR.defaultBlockState());
			}
			else if (serverLevel.getBlockState(checkForLavaPos).getBlock().equals(Blocks.LAVA)) {
				serverLevel.setBlockAndUpdate(checkForLavaPos, Blocks.OBSIDIAN.defaultBlockState());
			}
		}
	}

	public static BlockPos getTeleportPos(ServerLevel serverLevel, IdBounds border, int x, int z, int currentY) {
		if (WorldFunctions.isNether(serverLevel)) {
			return getNetherTeleportPos(serverLevel, border, x, z, currentY);
		}

		BlockPos surfacePos = BlockPosFunctions.getSurfaceBlockPos(serverLevel, x, z);
		boolean hasGround = !serverLevel.getBlockState(surfacePos.below()).isAir();
		if (!hasGround) {
			return new BlockPos(x, currentY, z);
		}

		return surfacePos;
	}

	public static BlockPos getNetherTeleportPos(ServerLevel serverLevel, IdBounds border, int x, int z, int currentY) {
		int roofHeight = serverLevel.dimensionType().logicalHeight();
		if (currentY >= roofHeight) {
			BlockPos roofSurfacePos = getRoofSurfacePos(serverLevel, x, z, roofHeight);
			if (roofSurfacePos != null) {
				return roofSurfacePos;
			}
		}

		BlockPos caveSpot = BlockPosFunctions.getSurfaceBlockPos(serverLevel, x, z);
		if (caveSpot.getY() < roofHeight) {
			return caveSpot;
		}

		int lowestY = serverLevel.getMinBuildHeight();
		for (BlockPos around : BlockPos.betweenClosed(x - 5, lowestY, z - 5, x + 5, roofHeight - 2, z + 5)) {
			boolean isInsideBorder = isInside(around.getX(), border.minX, border.maxX) && isInside(around.getZ(), border.minZ, border.maxZ);
			if (isInsideBorder && serverLevel.getBlockState(around).isAir() && serverLevel.getBlockState(around.above()).isAir()) {
				return around.immutable();
			}
		}

		int pocketY = Mth.clamp(currentY, lowestY + 5, roofHeight - 6);
		return new BlockPos(x, pocketY, z);
	}

	public static BlockPos getRoofSurfacePos(ServerLevel serverLevel, int x, int z, int roofHeight) {
		for (int y = serverLevel.getMaxBuildHeight() - 1; y >= roofHeight - 1; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			if (!serverLevel.getBlockState(pos).isAir()) {
				return pos.above();
			}
		}

		return null;
	}
}
