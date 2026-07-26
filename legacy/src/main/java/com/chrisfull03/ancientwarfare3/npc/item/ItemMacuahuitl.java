package com.chrisfull03.ancientwarfare3.npc.item;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.ModelLoaderHelper;
import com.chrisfull03.ancientwarfare3.npc.AncientWarfareNPC;

import javax.annotation.Nullable;
import java.util.List;

public class ItemMacuahuitl extends ItemSword implements IClientRegister {
	public ItemMacuahuitl(ToolMaterial material, String registryName) {
		super(material);
		setUnlocalizedName(registryName);
		setRegistryName(new ResourceLocation(AncientWarfareNPC.MOD_ID, registryName));
		setCreativeTab(AncientWarfareNPC.TAB);
		setMaxDamage(material.getMaxUses() - 100);
		AncientWarfareNPC.proxy.addClientRegister(this);
	}

	@Override
	public IRarity getForgeRarity(ItemStack stack) {
		return new IRarity() {
			@Override
			public TextFormatting getColor() {
				return TextFormatting.DARK_PURPLE;
			}

			@Override
			public String getName() {
				return "Dark Purple";
			}
		};
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClient() {
		ModelLoaderHelper.registerItem(this, "npc");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
		tooltip.add(I18n.format("item.macuahuitl.tooltip"));
	}

	@Override
	public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
		return repair.getItem() == Item.getItemFromBlock(Blocks.OBSIDIAN) || super.getIsRepairable(toRepair, repair);
	}
}
