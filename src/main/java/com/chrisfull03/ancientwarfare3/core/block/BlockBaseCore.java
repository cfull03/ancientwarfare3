package com.chrisfull03.ancientwarfare3.core.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;

public abstract class BlockBaseCore extends HorizontalDirectionalBlock implements EntityBlock {
	protected BlockBaseCore(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	protected static Properties woodStationProperties() {
		return Properties.of()
				.mapColor(MapColor.WOOD)
				.strength(2.0F)
				.sound(SoundType.WOOD)
				.noOcclusion();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction facing = context.getHorizontalDirection().getOpposite();
		if (invertFacing()) {
			facing = context.getHorizontalDirection();
		}
		return defaultBlockState().setValue(FACING, facing);
	}

	protected boolean invertFacing() {
		return false;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected abstract MapCodec<? extends BlockBaseCore> codec();
}
