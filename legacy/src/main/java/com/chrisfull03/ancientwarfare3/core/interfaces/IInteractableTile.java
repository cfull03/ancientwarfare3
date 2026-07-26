package com.chrisfull03.ancientwarfare3.core.interfaces;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;

import javax.annotation.Nullable;

public interface IInteractableTile {
	boolean onBlockClicked(EntityPlayer player, @Nullable EnumHand hand);
}
