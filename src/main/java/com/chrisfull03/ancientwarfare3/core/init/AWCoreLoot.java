package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ports AW2 {@code AWCoreLoot}: injects Core chest loot into vanilla dungeon chests,
 * and optionally rolls research notes when {@link AWCoreConfig#INCLUDE_RESEARCH_IN_CHESTS} is enabled.
 */
public final class AWCoreLoot {
	private static final ResourceKey<LootTable> RESEARCH_NOTES_INJECT =
			lootKey("chests/inject/research_notes");

	/**
	 * Vanilla chest loot table id → Core inject table id.
	 * {@code village_blacksmith} maps to 1.21 {@code village/village_weaponsmith}.
	 */
	private static final Map<ResourceLocation, ResourceKey<LootTable>> INJECT_TARGETS = injectTargets();

	private AWCoreLoot() {}

	private static Map<ResourceLocation, ResourceKey<LootTable>> injectTargets() {
		Map<ResourceLocation, ResourceKey<LootTable>> map = new LinkedHashMap<>();
		putInject(map, "chests/abandoned_mineshaft", "chests/inject/abandoned_mineshaft");
		putInject(map, "chests/desert_pyramid", "chests/inject/desert_pyramid");
		putInject(map, "chests/igloo_chest", "chests/inject/igloo_chest");
		putInject(map, "chests/jungle_temple", "chests/inject/jungle_temple");
		putInject(map, "chests/simple_dungeon", "chests/inject/simple_dungeon");
		putInject(map, "chests/stronghold_corridor", "chests/inject/stronghold_corridor");
		putInject(map, "chests/village/village_weaponsmith", "chests/inject/village_blacksmith");
		return Map.copyOf(map);
	}

	private static void putInject(Map<ResourceLocation, ResourceKey<LootTable>> map, String vanillaPath, String injectPath) {
		map.put(ResourceLocation.withDefaultNamespace(vanillaPath), lootKey(injectPath));
	}

	private static ResourceKey<LootTable> lootKey(String path) {
		return ResourceKey.create(Registries.LOOT_TABLE,
				ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, path));
	}

	@SubscribeEvent
	public static void onLootTableLoad(LootTableLoadEvent event) {
		ResourceKey<LootTable> injectTable = INJECT_TARGETS.get(event.getName());
		if (injectTable == null) {
			return;
		}
		injectLootTable(event.getTable(), "ancientwarfare_inject", injectTable);
		if (AWCoreConfig.INCLUDE_RESEARCH_IN_CHESTS.get()) {
			injectLootTable(event.getTable(), "ancientwarfare_research_notes", RESEARCH_NOTES_INJECT);
		}
	}

	/**
	 * Adds a single-roll pool that nests {@code injectTable} into {@code target}.
	 */
	public static void injectLootTable(LootTable target, String poolName, ResourceKey<LootTable> injectTable) {
		if (target.getPool(poolName) != null) {
			return;
		}
		target.addPool(LootPool.lootPool()
				.name(poolName)
				.setRolls(ConstantValue.exactly(1))
				.add(NestedLootTable.lootTableReference(injectTable))
				.build());
	}
}
