package com.chrisfull03.ancientwarfare3.structure.util;

import net.minecraft.block.properties.PropertyEnum;
import com.chrisfull03.ancientwarfare3.structure.block.WoodVariant;

public class BlockStateProperties {
	public static final PropertyEnum<WoodVariant> VARIANT = PropertyEnum.create("variant", WoodVariant.class);

	private BlockStateProperties() {}

}
