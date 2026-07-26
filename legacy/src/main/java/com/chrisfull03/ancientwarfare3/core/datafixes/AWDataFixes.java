package com.chrisfull03.ancientwarfare3.core.datafixes;

import net.minecraft.util.datafix.FixTypes;
import net.minecraftforge.common.util.CompoundDataFixer;
import net.minecraftforge.common.util.ModFixs;
import net.minecraftforge.fml.common.FMLCommonHandler;
import com.chrisfull03.ancientwarfare3.automation.datafixes.ItemMapDataWalker;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStorage;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStorageLarge;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStorageMedium;
import com.chrisfull03.ancientwarfare3.npc.datafixes.FactionEntityFixer;
import com.chrisfull03.ancientwarfare3.npc.datafixes.FactionExpansionEntityFixer;
import com.chrisfull03.ancientwarfare3.npc.datafixes.FactionExpansionItemFixer;
import com.chrisfull03.ancientwarfare3.npc.datafixes.FactionSpawnerItemFixer;
import com.chrisfull03.ancientwarfare3.npc.datafixes.FoodBundleDataFixer;
import com.chrisfull03.ancientwarfare3.npc.datafixes.NpcSkinFixer;
import com.chrisfull03.ancientwarfare3.npc.datafixes.RoutingOrderFilterCountsFixer;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCEntities;
import com.chrisfull03.ancientwarfare3.structure.datafixes.LootSettingsPotionRegistryNameFixer;
import com.chrisfull03.ancientwarfare3.structure.datafixes.TileLootFixer;
import com.chrisfull03.ancientwarfare3.structure.datafixes.WoodenCoffinFixer;

import static com.chrisfull03.ancientwarfare3.core.AncientWarfareCore.MOD_ID;

public class AWDataFixes {
	private AWDataFixes() {}

	private static final int DATA_FIXER_VERSION = 11;

	public static void registerDataFixes() {
		CompoundDataFixer dataFixer = FMLCommonHandler.instance().getDataFixer();
		AWNPCEntities.getNpcMap().values().forEach(npc -> NpcBase.registerFixesNpc(dataFixer, npc.getEntityClass()));
		ModFixs fixes = dataFixer.init(MOD_ID, DATA_FIXER_VERSION);
		fixes.registerFix(FixTypes.ENTITY, new VehicleOwnerFixer());
		fixes.registerFix(FixTypes.BLOCK_ENTITY, new TileOwnerFixer());
		fixes.registerFix(FixTypes.BLOCK_ENTITY, new TileIdFixer());
		fixes.registerFix(FixTypes.ENTITY, new FactionEntityFixer());
		fixes.registerFix(FixTypes.ITEM_INSTANCE, new FactionSpawnerItemFixer());
		fixes.registerFix(FixTypes.ITEM_INSTANCE, new ResearchNoteFixer());
		fixes.registerFix(FixTypes.ENTITY, new FactionExpansionEntityFixer());
		fixes.registerFix(FixTypes.ITEM_INSTANCE, new FactionExpansionItemFixer());
		fixes.registerFix(FixTypes.ITEM_INSTANCE, new RoutingOrderFilterCountsFixer());
		fixes.registerFix(FixTypes.ITEM_INSTANCE, new RoutingOrderFilterCountsFixer());
		fixes.registerFix(FixTypes.ITEM_INSTANCE, new FoodBundleDataFixer());
		fixes.registerFix(FixTypes.BLOCK_ENTITY, new TileLootFixer());
		fixes.registerFix(FixTypes.ENTITY, new NpcSkinFixer());
		dataFixer.registerWalker(FixTypes.BLOCK_ENTITY, new ItemMapDataWalker(
				new Class<?>[] {TileWarehouseStorage.class, TileWarehouseStorageMedium.class, TileWarehouseStorageLarge.class},
				"inventory/itemMap/entryList"));
		fixes.registerFix(FixTypes.BLOCK_ENTITY, new LootSettingsPotionRegistryNameFixer());
		fixes.registerFix(FixTypes.BLOCK_ENTITY, new WoodenCoffinFixer());
	}
}
