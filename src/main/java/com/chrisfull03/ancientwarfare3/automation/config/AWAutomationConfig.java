package com.chrisfull03.ancientwarfare3.automation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * NeoForge config port of AW2 {@code AWAutomationStatics}.
 * Skeleton values for torque / mailbox / worksite tuning; expand as tiles are ported.
 */
public final class AWAutomationConfig {
	/** AW2 {@code rpmToRpt} / {@code low_rpt} — client shaft animation. */
	public static final float RPM_TO_RPT = (float) (360.d / 60.d / 20.d);
	public static final float LOW_QUALITY_RPM = 100f;
	public static final float LOW_RPT = LOW_QUALITY_RPM * RPM_TO_RPT;
	public static final float TO_RADIANS = (float) (Math.PI / 180.d);

	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.DoubleValue TORQUE_TO_RF;
	public static final ModConfigSpec.IntValue ENERGY_NETWORK_UPDATE_FREQUENCY;
	public static final ModConfigSpec.BooleanValue ENABLE_SERVER_ENERGY_NETWORK;

	public static final ModConfigSpec.IntValue MAILBOX_TRAVEL_TIME_PER_BLOCK;
	public static final ModConfigSpec.IntValue MAILBOX_TRAVEL_TIME_PER_DIMENSION;

	public static final ModConfigSpec.DoubleValue LOW_EFFICIENCY_FACTOR;
	public static final ModConfigSpec.DoubleValue MED_EFFICIENCY_FACTOR;
	public static final ModConfigSpec.DoubleValue HIGH_EFFICIENCY_FACTOR;

	public static final ModConfigSpec.DoubleValue LOW_TRANSFER_MAX;
	public static final ModConfigSpec.DoubleValue MED_TRANSFER_MAX;
	public static final ModConfigSpec.DoubleValue HIGH_TRANSFER_MAX;

	public static final ModConfigSpec.DoubleValue LOW_CONDUIT_ENERGY_MAX;
	public static final ModConfigSpec.DoubleValue MED_CONDUIT_ENERGY_MAX;
	public static final ModConfigSpec.DoubleValue HIGH_CONDUIT_ENERGY_MAX;

	public static final ModConfigSpec.DoubleValue LOW_STORAGE_ENERGY_MAX;
	public static final ModConfigSpec.DoubleValue MED_STORAGE_ENERGY_MAX;
	public static final ModConfigSpec.DoubleValue HIGH_STORAGE_ENERGY_MAX;

	public static final ModConfigSpec.DoubleValue STIRLING_GENERATOR_OUTPUT;
	public static final ModConfigSpec.DoubleValue WATERWHEEL_GENERATOR_OUTPUT;
	public static final ModConfigSpec.DoubleValue HAND_CRANKED_GENERATOR_OUTPUT;
	public static final ModConfigSpec.DoubleValue WINDMILL_PER_SIZE_OUTPUT;

	public static final ModConfigSpec.BooleanValue ENABLE_CLIENT_ENERGY_ANIMATIONS;
	public static final ModConfigSpec.BooleanValue RENDER_WORK_BOUNDS;

	static {
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

		builder.comment("General Options — must match client and server.").push("01_general");
		TORQUE_TO_RF = builder.comment("RF energy units per one unit of torque. Zero or negative disables RF use.")
				.defineInRange("rf_energy_conversion_factor", 10.0D, 0.0D, Double.MAX_VALUE);
		ENERGY_NETWORK_UPDATE_FREQUENCY = builder.comment("Min ticks between energy network updates to clients.")
				.defineInRange("energy_network_update_frequency", 5, 0, 200);
		builder.pop();

		builder.comment("Server Options").push("02_server");
		ENABLE_SERVER_ENERGY_NETWORK = builder.comment("Enable energy tile network updates.")
				.define("enable_server_energy_network", true);
		MAILBOX_TRAVEL_TIME_PER_BLOCK = builder.comment("Ticks per block for mailbox item travel.")
				.defineInRange("mailbox_travel_time_per_block", 10, 0, Integer.MAX_VALUE);
		MAILBOX_TRAVEL_TIME_PER_DIMENSION = builder.comment("Ticks for cross-dimension mailbox travel.")
				.defineInRange("mailbox_travel_time_per_dimension", 100, 0, Integer.MAX_VALUE);

		LOW_EFFICIENCY_FACTOR = builder.defineInRange("low_quality_tile_energy_drain", 0.99990D, -1.0D, 1.0D);
		MED_EFFICIENCY_FACTOR = builder.defineInRange("med_quality_tile_energy_drain", 0.99995D, -1.0D, 1.0D);
		HIGH_EFFICIENCY_FACTOR = builder.defineInRange("high_quality_tile_energy_drain", 0.99999D, -1.0D, 1.0D);

		LOW_TRANSFER_MAX = builder.defineInRange("low_quality_tile_energy_transfer", 32.0D, -1.0D, Double.MAX_VALUE);
		MED_TRANSFER_MAX = builder.defineInRange("med_quality_tile_energy_transfer", 192.0D, -1.0D, Double.MAX_VALUE);
		HIGH_TRANSFER_MAX = builder.defineInRange("high_quality_tile_energy_transfer", 1024.0D, -1.0D, Double.MAX_VALUE);

		LOW_CONDUIT_ENERGY_MAX = builder.defineInRange("low_quality_conduit_energy_max", 32.0D, 0.0D, Double.MAX_VALUE);
		MED_CONDUIT_ENERGY_MAX = builder.defineInRange("med_quality_conduit_energy_max", 192.0D, 0.0D, Double.MAX_VALUE);
		HIGH_CONDUIT_ENERGY_MAX = builder.defineInRange("high_quality_conduit_energy_max", 1024.0D, 0.0D, Double.MAX_VALUE);

		LOW_STORAGE_ENERGY_MAX = builder.defineInRange("low_quality_storage_energy_max", 9600.0D, 0.0D, Double.MAX_VALUE);
		MED_STORAGE_ENERGY_MAX = builder.defineInRange("med_quality_storage_energy_max", 14400.0D, 0.0D, Double.MAX_VALUE);
		HIGH_STORAGE_ENERGY_MAX = builder.defineInRange("high_quality_storage_energy_max", 24000.0D, 0.0D, Double.MAX_VALUE);

		STIRLING_GENERATOR_OUTPUT = builder.defineInRange("stirling_generator_output_factor", 1.0D, 0.0D, Double.MAX_VALUE);
		WATERWHEEL_GENERATOR_OUTPUT = builder.defineInRange("waterwheel_generator_output_factor", 1.0D, 0.0D, Double.MAX_VALUE);
		HAND_CRANKED_GENERATOR_OUTPUT = builder.defineInRange("hand_cranked_generator_output_factor", 1.0D, 0.0D, Double.MAX_VALUE);
		WINDMILL_PER_SIZE_OUTPUT = builder.defineInRange("windmill_per_size_output_factor", 1.0D, 0.0D, Double.MAX_VALUE);
		builder.pop();

		builder.comment("Client Options").push("03_client");
		ENABLE_CLIENT_ENERGY_ANIMATIONS = builder.comment("Animate torque tiles on the client.")
				.define("enable_client_energy_animations", true);
		RENDER_WORK_BOUNDS = builder.comment("Render worksite bounds outlines.")
				.define("render_work_bounds", true);
		builder.pop();

		SPEC = builder.build();
	}

	private AWAutomationConfig() {}
}
