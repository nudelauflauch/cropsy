package net.stehschnitzel.cropsy;

import net.minecraftforge.common.ForgeConfigSpec;

public class CropsyConfig {
	public static ForgeConfigSpec.IntValue random_picker;
	public static ForgeConfigSpec.BooleanValue spawn;

	public static void register () {
        ForgeConfigSpec.Builder COMMON_BUILDER = new ForgeConfigSpec.Builder();

		random_picker = COMMON_BUILDER.comment(
				"random_picker is the percent that not the selected block spawn but a carrot, a potato, wheat or a beetroot\nNormaly set to 2")
				.defineInRange("random_picker", 2, 0, 100);
		
		spawn = COMMON_BUILDER.comment(
				"I that is false there is no chance that vegetables that are selected\nNormaly set to true")
				.define("random_picker", true);
	}
}