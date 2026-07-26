package com.chrisfull03.ancientwarfare3.automation.render;

import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IExtendedBlockState;
import com.chrisfull03.ancientwarfare3.automation.block.BlockFlywheelController;
import com.chrisfull03.ancientwarfare3.automation.render.property.AutomationProperties;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileFlywheelController;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque;

public class FlywheelControllerAnimationRenderer extends TorqueAnimationRenderer<TileFlywheelController> {
	public FlywheelControllerAnimationRenderer() {
		super(FlywheelControllerRenderer.INSTANCE);
	}

	@Override
	protected IExtendedBlockState handleState(TileFlywheelController te, float partialTicks, IExtendedBlockState state) {
		state = super.handleState(te, partialTicks, state);

		state = state.withProperty(BlockFlywheelController.FLYWHEEL_ROTATION, te.getFlywheelRotation(partialTicks));
		EnumFacing d = te.getPrimaryFacing();
		ITorque.ITorqueTile inputNeighbor = te.getTorqueCache()[d.getOpposite().ordinal()];
		state = state.withProperty(AutomationProperties.USE_INPUT, inputNeighbor != null && inputNeighbor.canOutputTorque(d) && inputNeighbor.useOutputRotation(d.getOpposite()));
		state = state.withProperty(AutomationProperties.INPUT_ROTATION, inputNeighbor != null ? inputNeighbor.getClientOutputRotation(d, partialTicks) : 0);

		return state;
	}
}
