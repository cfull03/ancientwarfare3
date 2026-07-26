package com.chrisfull03.ancientwarfare3.core.input;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Items that consume sneak+scroll for alternate cycling (client predicts, server confirms).
 */
public interface IScrollableItem {
	boolean onScrollUp(Level level, Player player, ItemStack stack);

	boolean onScrollDown(Level level, Player player, ItemStack stack);
}
