package com.chrisfull03.ancientwarfare3.automation.container;

import net.minecraft.entity.player.EntityPlayer;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.fruitfarm.WorkSiteFruitFarm;

public class ContainerWorksiteFruitFarm extends ContainerWorksiteBase<WorkSiteFruitFarm> {

	public ContainerWorksiteFruitFarm(EntityPlayer player, int x, int y, int z) {
		super(player, x, y, z);
		int layerY = 78;

		frontLabel = layerY;
		layerY += LABEL_GAP;
		layerY = addSlots(tileEntity.plantableInventory, 8, layerY) + 4;
		bottomLabel = layerY;
		layerY += LABEL_GAP;
		layerY = addSlots(tileEntity.miscInventory, 8, layerY) + 4;
		playerLabel = layerY;
		layerY += LABEL_GAP;
		guiHeight = addPlayerSlots(layerY) + 8;
	}

}
