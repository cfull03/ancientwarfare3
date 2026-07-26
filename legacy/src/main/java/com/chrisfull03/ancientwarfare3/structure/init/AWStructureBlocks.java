package com.chrisfull03.ancientwarfare3.structure.init;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry.ObjectHolder;
import net.minecraftforge.registries.IForgeRegistry;
import com.chrisfull03.ancientwarfare3.core.item.ItemBlockBase;
import com.chrisfull03.ancientwarfare3.core.util.InjectionTools;
import com.chrisfull03.ancientwarfare3.npc.item.ItemCoin;
import com.chrisfull03.ancientwarfare3.structure.AncientWarfareStructure;
import com.chrisfull03.ancientwarfare3.structure.block.BlockAdvancedLootChest;
import com.chrisfull03.ancientwarfare3.structure.block.BlockAdvancedSpawner;
import com.chrisfull03.ancientwarfare3.structure.block.BlockBench;
import com.chrisfull03.ancientwarfare3.structure.block.BlockBrazierEmber;
import com.chrisfull03.ancientwarfare3.structure.block.BlockBrazierFlame;
import com.chrisfull03.ancientwarfare3.structure.block.BlockChair;
import com.chrisfull03.ancientwarfare3.structure.block.BlockCoinStack;
import com.chrisfull03.ancientwarfare3.structure.block.BlockDecorativeFlag;
import com.chrisfull03.ancientwarfare3.structure.block.BlockDraftingStation;
import com.chrisfull03.ancientwarfare3.structure.block.BlockFirePit;
import com.chrisfull03.ancientwarfare3.structure.block.BlockGateProxy;
import com.chrisfull03.ancientwarfare3.structure.block.BlockGibbet;
import com.chrisfull03.ancientwarfare3.structure.block.BlockGoldenIdol;
import com.chrisfull03.ancientwarfare3.structure.block.BlockGoldenThrone;
import com.chrisfull03.ancientwarfare3.structure.block.BlockGravestone;
import com.chrisfull03.ancientwarfare3.structure.block.BlockIronCage;
import com.chrisfull03.ancientwarfare3.structure.block.BlockLootBasket;
import com.chrisfull03.ancientwarfare3.structure.block.BlockProtectionFlag;
import com.chrisfull03.ancientwarfare3.structure.block.BlockScissorSeat;
import com.chrisfull03.ancientwarfare3.structure.block.BlockSoundBlock;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStake;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStatue;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStoneCoffin;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStool;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStretchingRack;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStructureBuilder;
import com.chrisfull03.ancientwarfare3.structure.block.BlockStructureScanner;
import com.chrisfull03.ancientwarfare3.structure.block.BlockTable;
import com.chrisfull03.ancientwarfare3.structure.block.BlockTotemCube;
import com.chrisfull03.ancientwarfare3.structure.block.BlockTotemPart;
import com.chrisfull03.ancientwarfare3.structure.block.BlockTribalChair;
import com.chrisfull03.ancientwarfare3.structure.block.BlockTribalStool;
import com.chrisfull03.ancientwarfare3.structure.block.BlockUrn;
import com.chrisfull03.ancientwarfare3.structure.block.BlockWoodenCoffin;
import com.chrisfull03.ancientwarfare3.structure.block.BlockWoodenPost;
import com.chrisfull03.ancientwarfare3.structure.block.BlockWoodenThrone;
import com.chrisfull03.ancientwarfare3.structure.block.altar.BlockAltarCandle;
import com.chrisfull03.ancientwarfare3.structure.block.altar.BlockAltarLectern;
import com.chrisfull03.ancientwarfare3.structure.block.altar.BlockAltarLongCloth;
import com.chrisfull03.ancientwarfare3.structure.block.altar.BlockAltarShortCloth;
import com.chrisfull03.ancientwarfare3.structure.block.altar.BlockAltarSun;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockAdvancedSpawner;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockBrazierEmber;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockBrazierFlame;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockChair;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockColored;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockFirePit;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockFlag;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockGravestone;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockPosts;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockStoneCoffin;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockStretchingRack;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockStructureBuilder;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockTotemPart;
import com.chrisfull03.ancientwarfare3.structure.item.ItemBlockWoodenCoffin;
import com.chrisfull03.ancientwarfare3.structure.item.ItemLootChestPlacer;
import com.chrisfull03.ancientwarfare3.structure.item.ItemLootChestPlacer.LootContainerInfo;
import com.chrisfull03.ancientwarfare3.structure.item.ItemMultiBlock;
import com.chrisfull03.ancientwarfare3.structure.item.WoodItemBlock;
import com.chrisfull03.ancientwarfare3.structure.tile.TEGateProxy;
import com.chrisfull03.ancientwarfare3.structure.tile.TileAdvancedLootChest;
import com.chrisfull03.ancientwarfare3.structure.tile.TileAdvancedSpawner;
import com.chrisfull03.ancientwarfare3.structure.tile.TileAltarCandle;
import com.chrisfull03.ancientwarfare3.structure.tile.TileChair;
import com.chrisfull03.ancientwarfare3.structure.tile.TileColored;
import com.chrisfull03.ancientwarfare3.structure.tile.TileDecorativeFlag;
import com.chrisfull03.ancientwarfare3.structure.tile.TileDraftingStation;
import com.chrisfull03.ancientwarfare3.structure.tile.TileGravestone;
import com.chrisfull03.ancientwarfare3.structure.tile.TileLootBasket;
import com.chrisfull03.ancientwarfare3.structure.tile.TileProtectionFlag;
import com.chrisfull03.ancientwarfare3.structure.tile.TileSoundBlock;
import com.chrisfull03.ancientwarfare3.structure.tile.TileStake;
import com.chrisfull03.ancientwarfare3.structure.tile.TileStatue;
import com.chrisfull03.ancientwarfare3.structure.tile.TileStoneCoffin;
import com.chrisfull03.ancientwarfare3.structure.tile.TileStructureBuilder;
import com.chrisfull03.ancientwarfare3.structure.tile.TileStructureScanner;
import com.chrisfull03.ancientwarfare3.structure.tile.TileTotemPart;
import com.chrisfull03.ancientwarfare3.structure.tile.TileUrn;
import com.chrisfull03.ancientwarfare3.structure.tile.TileWoodenCoffin;

import static com.chrisfull03.ancientwarfare3.structure.AncientWarfareStructure.MOD_ID;

@SuppressWarnings("WeakerAccess") //need fields to be public static final for ObjectHolder annotation to work
@ObjectHolder(AncientWarfareStructure.MOD_ID)
@Mod.EventBusSubscriber(modid = AncientWarfareStructure.MOD_ID)
public class AWStructureBlocks {
	private AWStructureBlocks() {}

	public static final Block ADVANCED_SPAWNER = InjectionTools.nullValue();
	public static final Block GATE_PROXY = InjectionTools.nullValue();
	public static final Block DRAFTING_STATION = InjectionTools.nullValue();
	public static final Block STRUCTURE_BUILDER_TICKED = InjectionTools.nullValue();
	public static final Block SOUND_BLOCK = InjectionTools.nullValue();
	public static final Block STRUCTURE_SCANNER_BLOCK = InjectionTools.nullValue();
	public static final Block ADVANCED_LOOT_CHEST = InjectionTools.nullValue();
	public static final Block FIRE_PIT = InjectionTools.nullValue();
	public static final Block TOTEM_PART = InjectionTools.nullValue();
	public static final Block ALTAR_SHORT_CLOTH = InjectionTools.nullValue();
	public static final Block ALTAR_LONG_CLOTH = InjectionTools.nullValue();
	public static final Block ALTAR_CANDLE = InjectionTools.nullValue();
	public static final Block ALTAR_LECTERN = InjectionTools.nullValue();
	public static final Block ALTAR_SUN = InjectionTools.nullValue();
	public static final BlockProtectionFlag PROTECTION_FLAG = InjectionTools.nullValue();
	public static final BlockDecorativeFlag DECORATIVE_FLAG = InjectionTools.nullValue();
	public static final Block GOLDEN_IDOL = InjectionTools.nullValue();
	public static final Block ORC_TOTEM_1 = InjectionTools.nullValue();
	public static final Block ORC_TOTEM_2 = InjectionTools.nullValue();
	public static final Block ORC_TOTEM_2_LIT = InjectionTools.nullValue();
	public static final Block GOBLIN_TOTEM_1 = InjectionTools.nullValue();
	public static final Block GOBLIN_TOTEM_2 = InjectionTools.nullValue();
	public static final Block GOBLIN_TOTEM_2_LIT = InjectionTools.nullValue();
	public static final Block LOOT_BASKET = InjectionTools.nullValue();
	public static final Block BRAZIER_EMBER = InjectionTools.nullValue();
	public static final Block BRAZIER_FLAME = InjectionTools.nullValue();
	public static final Block WOODEN_COFFIN = InjectionTools.nullValue();
	public static final Block STONE_COFFIN = InjectionTools.nullValue();
	public static final Block STOOL = InjectionTools.nullValue();
	public static final Block URN = InjectionTools.nullValue();
	public static final Block TABLE = InjectionTools.nullValue();
	public static final Block CHAIR = InjectionTools.nullValue();
	public static final Block TRIBAL_STOOL = InjectionTools.nullValue();
	public static final Block WOODEN_THRONE = InjectionTools.nullValue();
	public static final Block GOLDEN_THRONE = InjectionTools.nullValue();
	public static final Block WOODEN_POST = InjectionTools.nullValue();
	public static final Block IRON_CAGE = InjectionTools.nullValue();
	public static final Block GIBBET = InjectionTools.nullValue();
	public static final Block STRETCHING_RACK = InjectionTools.nullValue();
	public static final Block STAKE = InjectionTools.nullValue();
	public static final Block BENCH = InjectionTools.nullValue();
	public static final Block TRIBAL_CHAIR = InjectionTools.nullValue();
	public static final Block SCISSOR_SEAT = InjectionTools.nullValue();
	public static final Block STATUE = InjectionTools.nullValue();
	public static final Block COIN_STACK_COPPER = InjectionTools.nullValue();
	public static final Block COIN_STACK_SILVER = InjectionTools.nullValue();
	public static final Block COIN_STACK_GOLD = InjectionTools.nullValue();
	public static final Block COIN_STACK_ANCIENT = InjectionTools.nullValue();
	public static final Block GRAVESTONE = InjectionTools.nullValue();

	@SubscribeEvent
	public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
		IForgeRegistry<Item> registry = event.getRegistry();

		registry.register(new ItemBlockAdvancedSpawner(ADVANCED_SPAWNER));
		registry.register(new ItemBlockBase(GATE_PROXY));
		registry.register(new ItemBlockBase(DRAFTING_STATION));
		registry.register(new ItemBlockStructureBuilder(STRUCTURE_BUILDER_TICKED));
		registry.register(new ItemBlockBase(SOUND_BLOCK));
		registry.register(new ItemBlockBase(STRUCTURE_SCANNER_BLOCK));
		registry.register(new ItemBlockBase(ADVANCED_LOOT_CHEST));
		registry.register(new ItemBlockFirePit(FIRE_PIT));
		registry.register(new ItemBlockTotemPart(TOTEM_PART));
		registry.register(new ItemBlockBrazierEmber(BRAZIER_EMBER));
		registry.register(new ItemBlockBrazierFlame(BRAZIER_FLAME));

		registry.register(new ItemBlockColored(ALTAR_SHORT_CLOTH));
		registry.register(new ItemBlockColored(ALTAR_LONG_CLOTH));
		registry.register(new ItemBlockColored(ALTAR_CANDLE));
		registry.register(new ItemBlockBase(ALTAR_LECTERN));
		registry.register(new ItemBlockBase(ALTAR_SUN));
		registry.register(new ItemBlockFlag(PROTECTION_FLAG));
		registry.register(new ItemBlockFlag(DECORATIVE_FLAG));
		registry.register(new ItemBlockBase(GOLDEN_IDOL));

		registry.register(new ItemBlockBase(ORC_TOTEM_1));
		registry.register(new ItemBlockBase(ORC_TOTEM_2));
		registry.register(new ItemBlockBase(ORC_TOTEM_2_LIT));
		registry.register(new ItemBlockBase(GOBLIN_TOTEM_1));
		registry.register(new ItemBlockBase(GOBLIN_TOTEM_2));
		registry.register(new ItemBlockBase(GOBLIN_TOTEM_2_LIT));

		registry.register(new ItemBlockBase(LOOT_BASKET));
		registry.register(new ItemBlockWoodenCoffin(WOODEN_COFFIN));
		registry.register(new ItemBlockStoneCoffin(STONE_COFFIN));
		registry.register(new WoodItemBlock(STOOL));
		registry.register(new ItemBlockBase(URN));
		registry.register(new WoodItemBlock(TABLE));
		registry.register(new ItemBlockChair(CHAIR));
		registry.register(new ItemBlockBase(TRIBAL_STOOL));
		registry.register(new ItemBlockBase(WOODEN_THRONE));
		registry.register(new ItemBlockBase(GOLDEN_THRONE));
		registry.register(new ItemBlockPosts(WOODEN_POST));
		registry.register(new ItemBlockPosts(IRON_CAGE));
		registry.register(new ItemBlockPosts(GIBBET));
		registry.register(new ItemBlockStretchingRack(STRETCHING_RACK));
		registry.register(new ItemMultiBlock(STAKE, new Vec3i(0, 0, 0), new Vec3i(0, 2, 0)));
		registry.register(new WoodItemBlock(BENCH));
		registry.register(new ItemMultiBlock(TRIBAL_CHAIR, new Vec3i(0, 0, 0), new Vec3i(0, 1, 0)));
		registry.register(new ItemMultiBlock(SCISSOR_SEAT, new Vec3i(0, 0, 0), new Vec3i(0, 1, 0)));
		registry.register(new ItemBlockBase(STATUE));
		registry.register(new ItemBlockBase(COIN_STACK_COPPER));
		registry.register(new ItemBlockBase(COIN_STACK_SILVER));
		registry.register(new ItemBlockBase(COIN_STACK_GOLD));
		registry.register(new ItemBlockBase(COIN_STACK_ANCIENT));
		registry.register(new ItemBlockGravestone(GRAVESTONE));

		registerLootContainers();
	}

	@SuppressWarnings("ConstantConditions")
	private static void registerLootContainers() {
		ItemLootChestPlacer.registerLootContainer(ADVANCED_LOOT_CHEST.getRegistryName().toString(), new ItemStack(ADVANCED_LOOT_CHEST), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER);
		ItemLootChestPlacer.registerLootContainer(LOOT_BASKET.getRegistryName().toString(), new ItemStack(LOOT_BASKET), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER);
		NonNullList<ItemStack> subBlocks = NonNullList.create();
		WOODEN_COFFIN.getSubBlocks(AncientWarfareStructure.TAB, subBlocks);
		subBlocks.forEach(subBlock -> ItemLootChestPlacer.registerLootContainer(
				subBlock.getItem().getRegistryName().toString() + "_" + ItemBlockWoodenCoffin.getVariant(subBlock), subBlock,
				(block, world, pos, sidePlacedOn, placer) -> ItemBlockWoodenCoffin.canPlace(world, pos, sidePlacedOn, placer)));
		subBlocks = NonNullList.create();
		STONE_COFFIN.getSubBlocks(AncientWarfareStructure.TAB, subBlocks);
		subBlocks.forEach(subBlock -> ItemLootChestPlacer.registerLootContainer(
				subBlock.getItem().getRegistryName().toString() + "_" + ItemBlockStoneCoffin.getVariant(subBlock), subBlock,
				(block, world, pos, sidePlacedOn, placer) -> ItemBlockStoneCoffin.canPlace(world, pos, sidePlacedOn, placer)));
		subBlocks = NonNullList.create();
		GRAVESTONE.getSubBlocks(AncientWarfareStructure.TAB, subBlocks);
		subBlocks.forEach(subBlock -> ItemLootChestPlacer.registerLootContainer(
				subBlock.getItem().getRegistryName().toString() + "_" + ItemBlockGravestone.getVariant(subBlock), subBlock,
				LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER));
		ItemLootChestPlacer.registerLootContainer(URN.getRegistryName().toString(), new ItemStack(URN), LootContainerInfo.SINGLE_BLOCK_PLACEMENT_CHECKER);
	}

	@SubscribeEvent
	public static void register(RegistryEvent.Register<Block> event) {
		IForgeRegistry<Block> registry = event.getRegistry();

		registry.register(new BlockAdvancedSpawner());
		registerTile(TileAdvancedSpawner.class, "advanced_spawner_tile");

		registry.register(new BlockGateProxy());
		registerTile(TEGateProxy.class, "gate_proxy_tile");

		registry.register(new BlockDraftingStation());
		registerTile(TileDraftingStation.class, "drafting_station_tile");

		registry.register(new BlockStructureBuilder());
		registerTile(TileStructureBuilder.class, "structure_builder_ticked_tile");

		registry.register(new BlockSoundBlock());
		registerTile(TileSoundBlock.class, "sound_block_tile");

		registry.register(new BlockStructureScanner());
		registerTile(TileStructureScanner.class, "structure_scanner_block_tile");

		registry.register(new BlockAdvancedLootChest());
		registerTile(TileAdvancedLootChest.class, "advanced_loot_chest_tile");

		registry.register(new BlockTotemPart());
		registerTile(TileTotemPart.class, "totem_part_tile");

		registry.register(new BlockFirePit());
		registry.register(new BlockBrazierFlame());
		registry.register(new BlockBrazierEmber());

		registry.register(new BlockAltarShortCloth());
		registry.register(new BlockAltarLongCloth());
		registerTile(TileColored.class, "colored_tile");
		registry.register(new BlockAltarCandle());
		registerTile(TileAltarCandle.class, "altar_candle_tile");
		registry.register(new BlockAltarLectern());
		registry.register(new BlockAltarSun());

		registry.register(new BlockProtectionFlag());
		registry.register(new BlockDecorativeFlag());
		registerTile(TileProtectionFlag.class, "protection_flag_tile");
		registerTile(TileDecorativeFlag.class, "decorative_flag_tile"); //TODO

		registry.register(new BlockGoldenIdol());

		registry.register(new BlockTotemCube("goblin_totem_1"));
		registry.register(new BlockTotemCube("goblin_totem_2"));
		registry.register(new BlockTotemCube("goblin_totem_2_lit", true));

		registry.register(new BlockTotemCube("orc_totem_1"));
		registry.register(new BlockTotemCube("orc_totem_2"));
		registry.register(new BlockTotemCube("orc_totem_2_lit", true));

		registry.register(new BlockLootBasket());
		registerTile(TileLootBasket.class, "loot_basket");

		registry.register(new BlockWoodenCoffin());
		registerTile(TileWoodenCoffin.class, "wooden_coffin");

		registry.register(new BlockStoneCoffin());
		registerTile(TileStoneCoffin.class, "stone_coffin");

		registry.register(new BlockStool());

		registry.register(new BlockUrn());
		registerTile(TileUrn.class, "urn_tile");

		registry.register(new BlockTable());

		registry.register(new BlockChair());
		registerTile(TileChair.class, "chair_tile");

		registry.register(new BlockTribalStool());

		registry.register(new BlockWoodenThrone());
		registry.register(new BlockGoldenThrone());
		registry.register(new BlockWoodenPost());
		registry.register(new BlockIronCage());
		registry.register(new BlockGibbet());
		registry.register(new BlockStretchingRack());
		registry.register(new BlockStake());
		registerTile(TileStake.class, "stake_tile");

		registry.register(new BlockBench());

		registry.register(new BlockTribalChair());
		registry.register(new BlockScissorSeat());

		registry.register(new BlockStatue());
		registerTile(TileStatue.class, "statue_tile");

		registry.register(new BlockCoinStack("coin_stack_copper", ItemCoin.CoinMetal.COPPER));
		registry.register(new BlockCoinStack("coin_stack_silver", ItemCoin.CoinMetal.SILVER));
		registry.register(new BlockCoinStack("coin_stack_gold", ItemCoin.CoinMetal.GOLD));
		registry.register(new BlockCoinStack("coin_stack_ancient", ItemCoin.CoinMetal.ANCIENT));

		registry.register(new BlockGravestone());
		registerTile(TileGravestone.class, "gravestone_tile");
	}

	private static void registerTile(Class<? extends TileEntity> teClass, String teId) {
		GameRegistry.registerTileEntity(teClass, new ResourceLocation(MOD_ID, teId));
	}
}
