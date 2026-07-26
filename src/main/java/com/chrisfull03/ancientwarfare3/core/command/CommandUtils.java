package com.chrisfull03.ancientwarfare3.core.command;

import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.network.PacketManualReload;
import com.chrisfull03.ancientwarfare3.core.util.FileUtils;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Minimal AW2 {@code /awutils} port: {@code reloadmanual} plus simple registry CSV exports.
 */
public final class CommandUtils {
	private static final Path EXPORT_PATH = Path.of(AWCoreConfig.CONFIG_PATH, "export");

	private CommandUtils() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("awutils")
				.requires(source -> source.hasPermission(2))
				.then(Commands.literal("reloadmanual")
						.executes(ctx -> {
							if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
								PacketDistributor.sendToPlayer(player, PacketManualReload.INSTANCE);
								ctx.getSource().sendSuccess(() -> Component.literal("Requested manual content reload"), true);
								return 1;
							}
							ctx.getSource().sendFailure(Component.literal("reloadmanual requires a player"));
							return 0;
						}))
				.then(Commands.literal("exportentities")
						.executes(ctx -> exportEntities(ctx.getSource(), "entitylist.csv"))
						.then(Commands.argument("fileName", StringArgumentType.string())
								.executes(ctx -> exportEntities(ctx.getSource(), StringArgumentType.getString(ctx, "fileName")))))
				.then(Commands.literal("exportbiomes")
						.executes(ctx -> exportBiomes(ctx.getSource(), "biomelist.csv"))
						.then(Commands.argument("fileName", StringArgumentType.string())
								.executes(ctx -> exportBiomes(ctx.getSource(), StringArgumentType.getString(ctx, "fileName")))))
				.then(Commands.literal("exportloottables")
						.executes(ctx -> exportLootTables(ctx.getSource(), "loottablelist.csv"))
						.then(Commands.argument("fileName", StringArgumentType.string())
								.executes(ctx -> exportLootTables(ctx.getSource(), StringArgumentType.getString(ctx, "fileName"))))));
	}

	private static int exportEntities(CommandSourceStack source, String fileName) {
		List<String> lines = new ArrayList<>();
		lines.add("Registry Name,Entity Class");
		BuiltInRegistries.ENTITY_TYPE.holders().forEach(holder ->
				lines.add(holder.key().location() + "," + holder.value().getBaseClass().getName()));
		lines.subList(1, lines.size()).sort(Comparator.naturalOrder());
		return writeExport(source, fileName, lines);
	}

	private static int exportBiomes(CommandSourceStack source, String fileName) {
		List<String> lines = new ArrayList<>();
		lines.add("Registry Name");
		source.registryAccess().registryOrThrow(Registries.BIOME).keySet().stream()
				.map(Object::toString)
				.sorted()
				.forEach(lines::add);
		return writeExport(source, fileName, lines);
	}

	private static int exportLootTables(CommandSourceStack source, String fileName) {
		List<String> lines = new ArrayList<>();
		lines.add("Registry Name");
		source.getServer().reloadableRegistries().getKeys(Registries.LOOT_TABLE).stream()
				.map(Object::toString)
				.sorted()
				.forEach(lines::add);
		return writeExport(source, fileName, lines);
	}

	private static int writeExport(CommandSourceStack source, String fileName, List<String> lines) {
		Path file = EXPORT_PATH.resolve(fileName);
		FileUtils.exportToFile(file, lines);
		source.sendSuccess(() -> Component.literal("File exported to " + file.toAbsolutePath()), true);
		return 1;
	}
}
