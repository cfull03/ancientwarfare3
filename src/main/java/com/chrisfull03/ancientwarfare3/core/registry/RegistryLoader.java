package com.chrisfull03.ancientwarfare3.core.registry;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.locating.IModFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Loads JSON registry files from config overrides and the mod jar (AW2 RegistryLoader port).
 */
public final class RegistryLoader {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Map<String, IRegistryDataParser> PARSERS = new HashMap<>();

	private RegistryLoader() {}

	public static void registerParser(IRegistryDataParser parser) {
		PARSERS.put(parser.getName(), parser);
	}

	public static void load() {
		load(parser -> true);
	}

	/** Reloads only registry JSON files matching the given parser type name (e.g. {@code manual_content}). */
	public static void reload(String type) {
		load(parser -> parser.getName().equals(type));
	}

	public static void load(Predicate<IRegistryDataParser> include) {
		Path overrideRoot = Path.of(AWCoreConfig.CONFIG_PATH, "registry");
		if (Files.isDirectory(overrideRoot)) {
			loadFromPath(overrideRoot, include);
		}

		IModFileInfo modInfo = ModList.get().getModFileById(AncientWarfareCore.MOD_ID);
		if (modInfo == null) {
			AncientWarfareCore.LOG.error("Could not locate mod file for {}", AncientWarfareCore.MOD_ID);
			return;
		}
		IModFile modFile = modInfo.getFile();
		Path root = modFile.findResource("assets", AncientWarfareCore.MOD_ID, "registry");
		if (Files.exists(root)) {
			loadFromPath(root, include);
		} else {
			AncientWarfareCore.LOG.warn("Registry path missing in mod file: {}", root);
		}
	}

	private static void loadFromPath(Path root, Predicate<IRegistryDataParser> include) {
		try (Stream<Path> walk = Files.walk(root)) {
			walk.filter(path -> path.toString().endsWith(".json"))
					.filter(path -> !path.getFileName().toString().startsWith("_"))
					.forEach(path -> parseFile(path, include));
		} catch (IOException e) {
			AncientWarfareCore.LOG.error("Failed walking registry path {}", root, e);
		}
	}

	private static void parseFile(Path path, Predicate<IRegistryDataParser> include) {
		try (BufferedReader reader = Files.newBufferedReader(path)) {
			JsonObject json = GSON.fromJson(reader, JsonObject.class);
			if (json == null || !json.has("type")) {
				return;
			}
			if (json.has("disabled") && GsonHelper.getAsBoolean(json, "disabled")) {
				return;
			}
			if (json.has("mod")) {
				String requiredMod = GsonHelper.getAsString(json, "mod");
				if (!ModList.get().isLoaded(requiredMod)) {
					return;
				}
			}
			String type = GsonHelper.getAsString(json, "type");
			IRegistryDataParser parser = PARSERS.get(type);
			if (parser == null || !include.test(parser)) {
				return;
			}
			parser.parse(json);
		} catch (IOException | JsonParseException | IllegalArgumentException e) {
			AncientWarfareCore.LOG.error("Failed parsing registry file {}", path, e);
		}
	}
}
