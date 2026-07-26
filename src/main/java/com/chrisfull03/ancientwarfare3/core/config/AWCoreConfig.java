package com.chrisfull03.ancientwarfare3.core.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * NeoForge config port of AW2 {@code AWCoreStatics}.
 * Shared tweak values used by NPC/vehicle/structure modules remain here for parity.
 */
public final class AWCoreConfig {
	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.BooleanValue DEBUG;
	public static final ModConfigSpec.BooleanValue FIRE_BLOCK_BREAK_EVENTS;
	public static final ModConfigSpec.BooleanValue INCLUDE_RESEARCH_IN_CHESTS;
	public static final ModConfigSpec.DoubleValue ENERGY_PER_WORK_UNIT;

	public static final ModConfigSpec.BooleanValue USE_RESEARCH_SYSTEM;
	public static final ModConfigSpec.BooleanValue ENABLE_RESEARCH_RESOURCE_USE;
	public static final ModConfigSpec.DoubleValue ENERGY_PER_RESEARCH_UNIT;
	public static final ModConfigSpec.IntValue RESEARCH_PER_TICK;

	public static final ModConfigSpec.BooleanValue NPC_DIALOGUE;
	public static final ModConfigSpec.BooleanValue NEMESIS_FACTIONS;
	public static final ModConfigSpec.BooleanValue ALLOW_STEALING;
	public static final ModConfigSpec.BooleanValue CHEST_PROTECTION;
	public static final ModConfigSpec.BooleanValue BLOCK_PROTECTION;
	public static final ModConfigSpec.BooleanValue COMBAT_NPCS_REQUIRE_FOOD;
	public static final ModConfigSpec.BooleanValue DEMONS_IMMUNE_TO_FIRE;

	public static final ModConfigSpec.DoubleValue BLOCK_PROTECTION_MULTI;
	public static final ModConfigSpec.IntValue CONQUER_THRESHOLD;
	public static final ModConfigSpec.IntValue GLOW_DURATION;
	public static final ModConfigSpec.IntValue BATTERING_RAM_BASE_DAMAGE;

	public static final String CONFIG_PATH = "config/ancientwarfare/";

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

		builder.comment("General Options").push("01_shared_settings");
		DEBUG = builder.comment("Enable extra debug console output and runtime checks.")
				.define("debug_output", false);
		builder.pop();

		builder.comment("Server Options").push("02_server_settings");
		FIRE_BLOCK_BREAK_EVENTS = builder.comment("Fire block-break events for automation/vehicles.")
				.define("fire_block_break_events", true);
		INCLUDE_RESEARCH_IN_CHESTS = builder.comment("Include research notes in dungeon loot chests.")
				.define("include_research_in_chests", true);
		ENERGY_PER_WORK_UNIT = builder.comment("Torque energy generated per worker work tick.")
				.defineInRange("energy_per_work_unit", 50.0D, 0.0D, Double.MAX_VALUE);
		builder.pop();

		builder.comment("Research Settings").push("06_research");
		USE_RESEARCH_SYSTEM = builder.comment("If false, all recipes are available without research.")
				.define("use_research_system", true);
		ENABLE_RESEARCH_RESOURCE_USE = builder.comment("If false, research does not consume resources.")
				.define("use_research_resources", true);
		ENERGY_PER_RESEARCH_UNIT = builder.comment("Energy consumed per research tick.")
				.defineInRange("energy_used_per_research_tick", 1.0D, 0.0D, Double.MAX_VALUE);
		RESEARCH_PER_TICK = builder.comment("Torque injected into research station each tick while its GUI is open.")
				.defineInRange("research_per_tick", 1, 0, 1000);
		builder.pop();

		builder.comment("AW2 Tweaked options").push("04_tweaks");
		NPC_DIALOGUE = builder.define("npc_dialogue", true);
		NEMESIS_FACTIONS = builder.define("nemesis_factions", true);
		ALLOW_STEALING = builder.define("allow_stealing", true);
		CHEST_PROTECTION = builder.define("loot_chest_protection", true);
		BLOCK_PROTECTION = builder.define("block_protection", true);
		COMBAT_NPCS_REQUIRE_FOOD = builder.define("combat_NPCs_require_food", true);
		DEMONS_IMMUNE_TO_FIRE = builder.define("demons_immune_to_fire", true);
		BLOCK_PROTECTION_MULTI = builder.defineInRange("block_protection_multiplier", 100.0D, 0.0D, 1_000_000.0D);
		CONQUER_THRESHOLD = builder.defineInRange("conquer_threshold", 5, 0, 1_000_000);
		GLOW_DURATION = builder.defineInRange("highlight_duration", 6000, 0, 1_000_000);
		BATTERING_RAM_BASE_DAMAGE = builder.defineInRange("battering_ram_base_damage", 5, 0, 1_000_000);
		builder.pop();

		SPEC = builder.build();
	}

	private AWCoreConfig() {}
}
