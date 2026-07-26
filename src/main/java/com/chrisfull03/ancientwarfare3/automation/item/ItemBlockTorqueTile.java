package com.chrisfull03.ancientwarfare3.automation.item;

import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueTransportShaft;
import com.chrisfull03.ancientwarfare3.automation.block.TorqueTier;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueBase;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableBlock;
import com.chrisfull03.ancientwarfare3.core.owner.IOwnable;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * AW2 {@code ItemBlockTorqueTile}: sets owner + primary facing on place; tier via {@link DataComponents#BLOCK_STATE}.
 */
public class ItemBlockTorqueTile extends BlockItem {
	private final IRotatableBlock rotatable;

	public ItemBlockTorqueTile(Block block, Properties properties) {
		super(block, properties);
		if (!(block instanceof IRotatableBlock rotatableBlock)) {
			throw new IllegalArgumentException("Must be a rotatable block");
		}
		this.rotatable = rotatableBlock;
	}

	@Override
	protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
		boolean placed = super.placeBlock(context, state);
		if (placed && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof TileTorqueBase te) {
			Player player = context.getPlayer();
			if (te instanceof IOwnable ownable && player != null) {
				ownable.setOwner(player);
			}
			Direction facing = player != null
					? BlockRotationHandler.getFaceForPlacement(player, rotatable, context.getClickedFace())
					: Direction.NORTH;
			te.setPrimaryFacing(facing);
		}
		return placed;
	}

	@Override
	public Component getName(ItemStack stack) {
		Block block = getBlock();
		if (block instanceof BlockTorqueTransportShaft) {
			TorqueTier tier = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
					.get(BlockTorqueTransportShaft.TIER);
			if (tier == null) {
				tier = TorqueTier.LIGHT;
			}
			return Component.translatable("tile.torque_shaft." + tier.getMeta() + ".name");
		}
		return Component.translatable("tile.hand_cranked_generator.0.name");
	}

	public static ItemStack shaftStack(Block block, TorqueTier tier) {
		ItemStack stack = new ItemStack(block);
		stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(BlockTorqueTransportShaft.TIER, tier));
		return stack;
	}
}
