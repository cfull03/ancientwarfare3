package com.chrisfull03.ancientwarfare3.core.input;

import com.chrisfull03.ancientwarfare3.core.network.PacketItemInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
class ItemInputCallback implements IInputCallback {
	private final IItemKeyInterface.ItemAltFunction altFunction;

	ItemInputCallback(IItemKeyInterface.ItemAltFunction altFunction) {
		this.altFunction = altFunction;
	}

	@Override
	public void onKeyPressed() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.screen != null || minecraft.player == null) {
			return;
		}
		if (!runAction(minecraft, InteractionHand.MAIN_HAND)) {
			runAction(minecraft, InteractionHand.OFF_HAND);
		}
	}

	private boolean runAction(Minecraft minecraft, InteractionHand hand) {
		ItemStack stack = minecraft.player.getItemInHand(hand);
		if (stack.getItem() instanceof IItemKeyInterface keyItem
				&& keyItem.onKeyActionClient(minecraft.player, stack, altFunction)) {
			PacketItemInteraction.sendToServer(altFunction);
			return true;
		}
		return false;
	}
}
