package com.chrisfull03.ancientwarfare3.vehicle.item;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;
import com.chrisfull03.ancientwarfare3.vehicle.missiles.IAmmo;

import javax.annotation.Nullable;
import java.util.List;

public class ItemAmmo extends ItemBaseVehicle {
	private String tooltipName;
	private String tooltipVehicleList;

	public ItemAmmo(ResourceLocation registryName, IAmmo ammo) {
		super(registryName.getResourcePath());
		if (!ammo.isAvailableAsItem())
			setCreativeTab(null);
		tooltipName = "item." + registryName.getResourcePath() + ".tooltip";
		tooltipVehicleList = "item." + registryName.getResourcePath() + ".tooltipVehicleList";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flagIn) {
		tooltip.add(I18n.format(tooltipName));
		tooltip.add(I18n.format(tooltipVehicleList));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		ModelLoaderHelper.registerItem(this, (i, m) -> new ModelResourceLocation(new ResourceLocation(AncientWarfareCore.MOD_ID, "vehicle/ammo"), "variant=" + getRegistryName().getResourcePath()));
	}
}
