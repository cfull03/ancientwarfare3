package com.chrisfull03.ancientwarfare3.automation.init;

import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.automation.block.BlockHandCrankedGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueTransportShaft;
import com.chrisfull03.ancientwarfare3.automation.item.ItemBlockTorqueTile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Automation block registry. AW2 names: {@code torque_shaft}, {@code hand_cranked_generator}.
 */
public final class AWAutomationBlocks {
	public static final DeferredRegister.Blocks BLOCKS =
			DeferredRegister.createBlocks(AncientWarfareAutomation.MOD_ID);

	public static final DeferredBlock<Block> TORQUE_SHAFT =
			BLOCKS.register("torque_shaft", BlockTorqueTransportShaft::new);
	public static final DeferredBlock<Block> HAND_CRANKED_GENERATOR =
			BLOCKS.register("hand_cranked_generator", BlockHandCrankedGenerator::new);

	public static final DeferredItem<BlockItem> TORQUE_SHAFT_ITEM =
			AWAutomationItems.ITEMS.register("torque_shaft",
					() -> new ItemBlockTorqueTile(TORQUE_SHAFT.get(), new Item.Properties()));
	public static final DeferredItem<BlockItem> HAND_CRANKED_GENERATOR_ITEM =
			AWAutomationItems.ITEMS.register("hand_cranked_generator",
					() -> new ItemBlockTorqueTile(HAND_CRANKED_GENERATOR.get(), new Item.Properties()));

	private AWAutomationBlocks() {}
}
