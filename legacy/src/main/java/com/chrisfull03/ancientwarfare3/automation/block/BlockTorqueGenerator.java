package com.chrisfull03.ancientwarfare3.automation.block;

import net.minecraft.block.material.Material;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.RotationType;

public abstract class BlockTorqueGenerator extends BlockTorqueBase {

	protected BlockTorqueGenerator(String regName) {
		super(Material.ROCK, regName);
	}

	@Override
	public RotationType getRotationType() {
		return RotationType.FOUR_WAY;
	}

	@Override
	public boolean invertFacing() {
		return false;
	}

}
