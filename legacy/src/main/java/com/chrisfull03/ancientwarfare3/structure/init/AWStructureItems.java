package com.chrisfull03.ancientwarfare3.structure.init;

import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry.ObjectHolder;
import net.minecraftforge.registries.IForgeRegistry;
import com.chrisfull03.ancientwarfare3.core.util.InjectionTools;
import com.chrisfull03.ancientwarfare3.structure.AncientWarfareStructure;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockColored;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockInfo;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockStructureBuilder;
import com.chrisfull03.ancientwarfare3.structure.item.ItemConstructionTool;
import com.chrisfull03.ancientwarfare3.structure.item.ItemConstructionToolLakes;
import com.chrisfull03.ancientwarfare3.structure.item.ItemGateSpawner;
import com.chrisfull03.ancientwarfare3.structure.item.ItemLootChestPlacer;
import com.chrisfull03.ancientwarfare3.structure.item.ItemSpawnerPlacer;
import com.chrisfull03.ancientwarfare3.structure.item.ItemStructureBuilder;
import com.chrisfull03.ancientwarfare3.structure.item.ItemStructureBuilderWorldGen;
import com.chrisfull03.ancientwarfare3.structure.item.ItemStructureScanner;
import com.chrisfull03.ancientwarfare3.structure.item.ItemTownBuilder;

@ObjectHolder(AncientWarfareStructure.MOD_ID)
@Mod.EventBusSubscriber(modid = AncientWarfareStructure.MOD_ID)
public class AWStructureItems {
	private AWStructureItems() {}

	public static final ItemGateSpawner GATE_SPAWNER = InjectionTools.nullValue();
	public static final Item STRUCTURE_SCANNER = InjectionTools.nullValue();
	public static final Item TOTEM_PART = InjectionTools.nullValue();
	public static final ItemBlockStructureBuilder STRUCTURE_BUILDER_TICKED = InjectionTools.nullValue();
	public static final ItemBlockColored ALTAR_CANDLE = InjectionTools.nullValue();
	public static final ItemBlockColored ALTAR_SHORT_CLOTH = InjectionTools.nullValue();
	public static final ItemBlockColored ALTAR_LONG_CLOTH = InjectionTools.nullValue();

	@SubscribeEvent
	public static void register(RegistryEvent.Register<Item> event) {
		IForgeRegistry<Item> registry = event.getRegistry();
		registry.register(new ItemStructureScanner("structure_scanner"));
		registry.register(new ItemStructureBuilder("structure_builder"));
		registry.register(new ItemStructureBuilderWorldGen("structure_builder_world_gen"));
		registry.register(new ItemTownBuilder("town_builder"));
		registry.register(new ItemSpawnerPlacer("spawner_placer"));
		registry.register(new ItemGateSpawner("gate_spawner"));
		registry.register(new ItemConstructionTool("construction_tool"));
		registry.register(new ItemConstructionToolLakes("construction_tool_lakes"));
		registry.register(new ItemBlockInfo("block_info_clicker"));
		registry.register(new ItemLootChestPlacer());
	}
}
