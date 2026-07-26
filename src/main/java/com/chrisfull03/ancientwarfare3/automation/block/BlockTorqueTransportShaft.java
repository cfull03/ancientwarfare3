package com.chrisfull03.ancientwarfare3.automation.block;

import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlockEntities;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueBase;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaft;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftHeavy;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftLight;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaftMedium;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.RotationType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlockTorqueTransportShaft extends BlockTorqueBase {
	public static final MapCodec<BlockTorqueTransportShaft> CODEC = simpleCodec(props -> new BlockTorqueTransportShaft());
	public static final EnumProperty<TorqueTier> TIER = EnumProperty.create("tier", TorqueTier.class);

	private static final VoxelShape SHAPE_X = Shapes.box(0.0, 0.1875, 0.1875, 1.0, 0.8125, 0.8125);
	private static final VoxelShape SHAPE_Y = Shapes.box(0.1875, 0.0, 0.1875, 0.8125, 1.0, 0.8125);
	private static final VoxelShape SHAPE_Z = Shapes.box(0.1875, 0.1875, 0.0, 0.8125, 0.8125, 1.0);

	public BlockTorqueTransportShaft() {
		super(torqueProperties());
		registerDefaultState(stateDefinition.any().setValue(TIER, TorqueTier.LIGHT));
	}

	@Override
	protected MapCodec<? extends BlockTorqueBase> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TIER);
	}

	@Override
	public RotationType getRotationType() {
		return RotationType.SIX_WAY;
	}

	@Override
	public boolean invertFacing() {
		return false;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return switch (state.getValue(TIER)) {
			case LIGHT -> new TileTorqueShaftLight(pos, state);
			case MEDIUM -> new TileTorqueShaftMedium(pos, state);
			case HEAVY -> new TileTorqueShaftHeavy(pos, state);
		};
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return switch (state.getValue(TIER)) {
			case LIGHT -> level.isClientSide
					? createTickerHelper(type, AWAutomationBlockEntities.TORQUE_SHAFT_LIGHT_TILE.get(), TileTorqueBase::clientTick)
					: createTickerHelper(type, AWAutomationBlockEntities.TORQUE_SHAFT_LIGHT_TILE.get(), TileTorqueBase::serverTick);
			case MEDIUM -> level.isClientSide
					? createTickerHelper(type, AWAutomationBlockEntities.TORQUE_SHAFT_MEDIUM_TILE.get(), TileTorqueBase::clientTick)
					: createTickerHelper(type, AWAutomationBlockEntities.TORQUE_SHAFT_MEDIUM_TILE.get(), TileTorqueBase::serverTick);
			case HEAVY -> level.isClientSide
					? createTickerHelper(type, AWAutomationBlockEntities.TORQUE_SHAFT_HEAVY_TILE.get(), TileTorqueBase::clientTick)
					: createTickerHelper(type, AWAutomationBlockEntities.TORQUE_SHAFT_HEAVY_TILE.get(), TileTorqueBase::serverTick);
		};
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (level.getBlockEntity(pos) instanceof TileTorqueShaft tile) {
			return switch (tile.getPrimaryFacing().getAxis()) {
				case X -> SHAPE_X;
				case Y -> SHAPE_Y;
				case Z -> SHAPE_Z;
			};
		}
		return SHAPE_Z;
	}
}
