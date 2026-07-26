package com.chrisfull03.ancientwarfare3.automation.block;

import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlockEntities;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileHandCrankedGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueBase;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.RotationType;
import com.chrisfull03.ancientwarfare3.core.owner.IOwnable;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlockHandCrankedGenerator extends BlockTorqueBase {
	public static final MapCodec<BlockHandCrankedGenerator> CODEC = simpleCodec(props -> new BlockHandCrankedGenerator());

	public BlockHandCrankedGenerator() {
		super(torqueProperties());
	}

	@Override
	protected MapCodec<? extends BlockTorqueBase> codec() {
		return CODEC;
	}

	@Override
	public RotationType getRotationType() {
		return RotationType.FOUR_WAY;
	}

	@Override
	public boolean invertFacing() {
		return false;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileHandCrankedGenerator(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide) {
			return createTickerHelper(type, AWAutomationBlockEntities.HAND_CRANKED_GENERATOR_TILE.get(), TileTorqueBase::clientTick);
		}
		return createTickerHelper(type, AWAutomationBlockEntities.HAND_CRANKED_GENERATOR_TILE.get(), TileTorqueBase::serverTick);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (placer instanceof Player player && level.getBlockEntity(pos) instanceof IOwnable ownable) {
			ownable.setOwner(player);
		}
	}
}
