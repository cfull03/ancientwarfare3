package com.chrisfull03.ancientwarfare3.core.tile;

import com.chrisfull03.ancientwarfare3.core.crafting.AWCraftingManager;
import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.RecipeResourceLocation;
import com.chrisfull03.ancientwarfare3.core.crafting.wrappers.NoRecipeWrapper;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.util.InventoryTools;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CraftingRecipeMemory {
	private final BlockEntity tileEntity;
	private ICraftingRecipe recipe = NoRecipeWrapper.INSTANCE;
	private RecipeResourceLocation savedRecipe = RecipeResourceLocation.NO_RECIPE_REGISTRY_NAME;

	public final ItemStackHandler bookSlot = new ItemStackHandler(1) {
		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			return ItemResearchBook.getResearcherName(stack) != null ? super.insertItem(slot, stack, simulate) : stack;
		}

		@Override
		protected void onContentsChanged(int slot) {
			tileEntity.setChanged();
		}
	};

	public final ResultContainer outputSlot = new ResultContainer();

	private final AbstractContainerMenu matrixMenu = new AbstractContainerMenu(null, -1) {
		@Override
		public ItemStack quickMoveStack(Player player, int index) {
			return ItemStack.EMPTY;
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void slotsChanged(net.minecraft.world.Container container) {
			tileEntity.setChanged();
			updateOutput();
		}
	};

	public final TransientCraftingContainer craftMatrix = new TransientCraftingContainer(matrixMenu, 3, 3);

	public List<ItemStack> getCraftingStacks() {
		List<ItemStack> ret = NonNullList.create();
		for (int slot = 0; slot < craftMatrix.getContainerSize(); slot++) {
			ret.add(craftMatrix.getItem(slot));
		}
		return ret;
	}

	public CraftingRecipeMemory(BlockEntity tileEntity) {
		this.tileEntity = tileEntity;
	}

	public void dropInventory() {
		if (tileEntity.getLevel() == null) {
			return;
		}
		InventoryTools.dropItemsInWorld(tileEntity.getLevel(), bookSlot, tileEntity.getBlockPos());
		InventoryTools.dropItemsInWorld(tileEntity.getLevel(), craftMatrix, tileEntity.getBlockPos());
	}

	@Nullable
	public String getCrafterName() {
		return ItemResearchBook.getResearcherName(bookSlot.getStackInSlot(0));
	}

	public void readFromNBT(CompoundTag tag, HolderLookup.Provider registries) {
		if (tag.contains("bookSlot")) {
			bookSlot.deserializeNBT(registries, tag.getCompound("bookSlot"));
		}
		if (tag.contains("outputSlot")) {
			InventoryTools.readInventoryFromNBT(outputSlot, tag.getCompound("outputSlot"), registries);
		}
		if (tag.contains("craftMatrix")) {
			InventoryTools.readInventoryFromNBT(craftMatrix, tag.getCompound("craftMatrix"), registries);
		}
		savedRecipe = RecipeResourceLocation.deserialize(tag.getString("recipe"));
		resolveRecipe();
		updateOutput();
	}

	public CompoundTag writeToNBT(CompoundTag tag, HolderLookup.Provider registries) {
		tag.put("bookSlot", bookSlot.serializeNBT(registries));
		tag.put("outputSlot", InventoryTools.writeInventoryToNBT(outputSlot, new CompoundTag(), registries));
		tag.put("craftMatrix", InventoryTools.writeInventoryToNBT(craftMatrix, new CompoundTag(), registries));
		tag.putString("recipe", getRecipe().getRegistryName().toString());
		return tag;
	}

	private void resolveRecipe() {
		if (tileEntity.getLevel() != null) {
			recipe = AWCraftingManager.getRecipe(savedRecipe, tileEntity.getLevel());
		}
	}

	public void setRecipe(ICraftingRecipe recipe) {
		this.recipe = recipe;
		this.savedRecipe = recipe.getRegistryName();
		updateOutput();
	}

	private void updateOutput() {
		outputSlot.setItem(0, getRecipe().getCraftingResult(craftMatrix, tileEntity.getLevel()));
	}

	public ICraftingRecipe getRecipe() {
		if (!recipe.isValid() && savedRecipe.getRecipeType() != RecipeResourceLocation.RecipeType.NONE && tileEntity.getLevel() != null) {
			resolveRecipe();
		}
		return recipe;
	}

	public ItemStack getCraftingResult(CraftingContainer invCrafting) {
		return getRecipe().getCraftingResult(invCrafting, tileEntity.getLevel());
	}

	public NonNullList<ItemStack> getRemainingItems(CraftingContainer invCrafting) {
		return getRecipe().getRemainingItems(invCrafting, tileEntity.getLevel());
	}
}
