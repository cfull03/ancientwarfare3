package com.chrisfull03.ancientwarfare3.core.interfaces;

import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Tooltip;

public interface ITooltipRenderer {

	public void handleItemStackTooltipRender(ItemStack itemStack, int mouseX, int mouseY);

	public void handleElementTooltipRender(Tooltip tooltip, int mouseX, int mouseY);

}
