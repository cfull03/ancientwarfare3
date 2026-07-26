package com.chrisfull03.ancientwarfare3.automation.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.block.BlockBase;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;

public abstract class BlockBaseAutomation extends BlockBase implements IClientRegister {

	public BlockBaseAutomation(Material material, String regName) {
		super(material, AncientWarfareAutomation.MOD_ID, regName);
		setCreativeTab(AncientWarfareAutomation.TAB);

		AncientWarfareAutomation.proxy.addClientRegister(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		final ResourceLocation assetLocation = new ResourceLocation(AncientWarfareCore.MOD_ID, "automation/" + getRegistryName().getResourcePath());

		ModelLoader.setCustomStateMapper(this, new StateMapperBase() {
			@Override
			@SideOnly(Side.CLIENT)
			protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
				return new ModelResourceLocation(assetLocation, getPropertyString(state.getProperties()));
			}
		});

		ModelLoaderHelper.registerItem(this, "automation", "normal");
	}
}
