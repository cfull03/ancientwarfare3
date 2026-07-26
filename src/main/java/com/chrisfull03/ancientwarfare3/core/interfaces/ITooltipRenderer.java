package com.chrisfull03.ancientwarfare3.core.interfaces;

import com.chrisfull03.ancientwarfare3.core.gui.elements.Tooltip;
import net.minecraft.world.item.ItemStack;

public interface ITooltipRenderer {
	void handleItemStackTooltipRender(ItemStack itemStack, int mouseX, int mouseY);

	void handleElementTooltipRender(Tooltip tooltip, int mouseX, int mouseY);
}
