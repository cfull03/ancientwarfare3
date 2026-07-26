package com.chrisfull03.ancientwarfare3.automation.render;

import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IExtendedBlockState;
import com.chrisfull03.ancientwarfare3.automation.block.BlockTorqueTransportShaft;
import com.chrisfull03.ancientwarfare3.automation.render.property.AutomationProperties;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaft;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque;
import com.chrisfull03.ancientwarfare3.core.render.property.CoreProperties;

public class TorqueShaftAnimationRenderer extends TorqueAnimationRenderer<TileTorqueShaft> {

	public TorqueShaftAnimationRenderer() {
		super(TorqueShaftRenderer.INSTANCE);
	}

	@Override
	protected IExtendedBlockState handleState(TileTorqueShaft shaft, float partialTicks, IExtendedBlockState state) {
		state = super.handleState(shaft, partialTicks, state);
		state = state.withProperty(BlockTorqueTransportShaft.HAS_NEXT, shaft.next() != null);
		state = state.withProperty(BlockTorqueTransportShaft.HAS_PREVIOUS, shaft.prev() != null);

		EnumFacing facing = state.getValue(CoreProperties.UNLISTED_FACING);

		ITorque.ITorqueTile itt = shaft.getTorqueCache()[facing.getOpposite().ordinal()];
		state = state.withProperty(AutomationProperties.USE_INPUT, itt != null && itt.canOutputTorque(facing) && itt.useOutputRotation(null));
		state = state.withProperty(AutomationProperties.INPUT_ROTATION, itt != null ? itt.getClientOutputRotation(facing, partialTicks) : 0);

		return state;
	}
}
