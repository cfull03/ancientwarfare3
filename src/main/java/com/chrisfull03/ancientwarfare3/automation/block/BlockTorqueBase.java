package com.chrisfull03.ancientwarfare3.automation.block;

import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueBase;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableBlock;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableTile;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public abstract class BlockTorqueBase extends Block implements EntityBlock, IRotatableBlock {
	protected BlockTorqueBase(Properties properties) {
		super(properties);
	}

	protected static Properties torqueProperties() {
		return Properties.of()
				.mapColor(MapColor.STONE)
				.strength(2.0F)
				.sound(SoundType.STONE)
				.noOcclusion();
	}

	@Override
	protected abstract MapCodec<? extends BlockTorqueBase> codec();

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.getBlockEntity(pos) instanceof TileTorqueBase tile) {
			return tile.onBlockClicked(player) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
		if (level.getBlockEntity(pos) instanceof TileTorqueBase tile) {
			tile.onNeighborTileChanged();
		}
		super.neighborChanged(state, level, pos, block, fromPos, isMoving);
	}

	@Override
	public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation) {
		if (level.getBlockEntity(pos) instanceof IRotatableTile tile) {
			Direction facing = tile.getPrimaryFacing();
			Direction rotated = rotation.rotate(facing);
			if (getRotationType() == BlockRotationHandler.RotationType.FOUR_WAY
					&& rotated.getAxis() == Direction.Axis.Y) {
				return state;
			}
			if (facing != rotated) {
				tile.setPrimaryFacing(rotated);
			}
		}
		return state;
	}

	@Override
	protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
		BlockEntity be = level.getBlockEntity(pos);
		return be instanceof TileTorqueBase tile && tile.handleClientEvent(id, param);
	}

	@Nullable
	@SuppressWarnings("unchecked")
	protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
			BlockEntityType<A> actual, BlockEntityType<E> expected, BlockEntityTicker<? super E> ticker) {
		return expected == actual ? (BlockEntityTicker<A>) ticker : null;
	}

	/** Placement facing is applied by {@link com.chrisfull03.ancientwarfare3.automation.item.ItemBlockTorqueTile}. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState();
	}
}
