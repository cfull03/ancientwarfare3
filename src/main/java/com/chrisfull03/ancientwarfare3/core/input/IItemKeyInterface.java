package com.chrisfull03.ancientwarfare3.core.input;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Implemented by items that receive server-side alternate key-action events.
 * The key is determined client-side; the item only reacts.
 */
public interface IItemKeyInterface {

	enum ItemAltFunction {
		ALT_FUNCTION_1,
		ALT_FUNCTION_2,
		ALT_FUNCTION_3,
		ALT_FUNCTION_4,
		ALT_FUNCTION_5
	}

	/**
	 * Called client-side before sending a packet to the server.
	 *
	 * @return true to send the activation packet
	 */
	boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction);

	/**
	 * Called server-side when a client presses an alt item-use keybind.
	 */
	void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction);
}
