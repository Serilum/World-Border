package com.serilum.worldborder.config;

import com.serilum.collective.config.DuskConfig;
import com.serilum.worldborder.util.Reference;
import com.serilum.worldborder.util.Util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<>();

	@Entry(registry = "dimension", bounds = true, sync = true) public static String borders = "minecraft:overworld=-5000|-5000|5000|5000,minecraft:the_end=-5000|-5000|5000|5000";
	@Entry public static boolean shouldLoopToOppositeBorder = true;
	@Entry(min = 0, max = 1000) public static int distanceTeleportedBack = 10;
	@Entry public static boolean showBorder = true;
	@Entry(registry = "dimension", rgb = true, sync = true) public static String borderColours = "minecraft:overworld=32|160|255,minecraft:the_nether=111|54|52,minecraft:the_end=169|125|169";

	public static void initConfig() {
		configMetaData.put("borders", Arrays.asList(
			"The border of each dimension, from its lowest to its highest x and z. A side set to '*' (empty on the screen) has no border."
		));
		configMetaData.put("shouldLoopToOppositeBorder", Arrays.asList(
			"When enabled, instead of teleporting the player inside near where they were, teleports them from the positive to the negative x/z coord and vice versa."
		));
		configMetaData.put("distanceTeleportedBack", Arrays.asList(
			"The amount of blocks the player is teleported inside after hitting the border."
		));
		configMetaData.put("showBorder", Arrays.asList(
			"Shows the border with Minecraft's world border effect when you get close. Needs the mod on the client."
		));
		configMetaData.put("borderColours", Arrays.asList(
			"The colour of the visible border in each dimension. A dimension not listed uses Minecraft's own border blue."
		));

		DuskConfig.addOldSettingsMerger(Reference.MOD_ID, Util::addOldBorderSettings);
		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}