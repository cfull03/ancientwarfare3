package com.chrisfull03.ancientwarfare3.automation.render;

import net.minecraftforge.common.property.IExtendedBlockState;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWindmillBlade;
import com.chrisfull03.ancientwarfare3.automation.render.property.AutomationProperties;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.multiblock.TileWindmillBlade;
import com.chrisfull03.ancientwarfare3.core.render.property.CoreProperties;

public class WindmillBladeAnimationRenderer extends BaseAnimationRenderer<TileWindmillBlade> {

	public WindmillBladeAnimationRenderer() {
		super(WindmillBladeRenderer.INSTANCE);
	}

	@Override
	protected IExtendedBlockState handleState(TileWindmillBlade blade, float partialTicks, IExtendedBlockState state) {
		state = state.withProperty(BlockWindmillBlade.FORMED, blade.isFormed());
		state = state.withProperty(AutomationProperties.IS_CONTROL, blade.isControl());
		state = state.withProperty(AutomationProperties.HEIGHT, blade.getWindmillSize());
		state = state.withProperty(AutomationProperties.ROTATION, blade.getRotation(partialTicks));
		state = state.withProperty(CoreProperties.UNLISTED_HORIZONTAL_FACING, blade.getDirection());
		state = state.withProperty(AutomationProperties.DYNAMIC, true);

		return state;
	}
}
