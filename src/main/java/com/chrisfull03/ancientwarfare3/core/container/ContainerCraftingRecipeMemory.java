package com.chrisfull03.ancientwarfare3.core.container;

import com.chrisfull03.ancientwarfare3.core.crafting.AWCraftingManager;
import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.RecipeResourceLocation;
import com.chrisfull03.ancientwarfare3.core.crafting.wrappers.NoRecipeWrapper;
import com.chrisfull03.ancientwarfare3.core.inventory.SlotResearchCrafting;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.network.PacketGui;
import com.chrisfull03.ancientwarfare3.core.tile.CraftingRecipeMemory;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ContainerCraftingRecipeMemory {
	private static final String RECIPE_TAG = "recipe";
	private static final String FORCE_SET_TAG = "forceSet";
	private final SlotResearchCrafting craftingSlot;
	private final CraftingRecipeMemory craftingRecipeMemory;
	private final Player player;

	private boolean updatePending = false;
	private int selectedRecipeIndex = -1;
	private boolean recipeUpdateCooldown = false;
	private long cooldownTime = 0;
	private boolean isOpening = false;

	private final List<Slot> slots = new ArrayList<>();
	private List<ICraftingRecipe> recipes = new ArrayList<>();
	private final Level world;

	public List<Slot> getSlots() {
		return slots;
	}

	public List<Slot> getCraftingMatrixSlots() {
		return slots.subList(2, slots.size());
	}

	public List<ItemStack> getCraftingStacks() {
		List<ItemStack> ret = NonNullList.create();
		getCraftingMatrixSlots().forEach(slot -> ret.add(slot.getItem()));
		return ret;
	}

	public CraftingContainer getCraftMatrix() {
		return craftingRecipeMemory.craftMatrix;
	}

	public ContainerCraftingRecipeMemory(CraftingRecipeMemory craftingRecipeMemory, Player player) {
		this.craftingRecipeMemory = craftingRecipeMemory;
		this.player = player;
		this.world = player.level();

		CraftingContainer inventory = craftingRecipeMemory.craftMatrix;

		craftingSlot = new SlotResearchCrafting(player, craftingRecipeMemory, inventory, craftingRecipeMemory.outputSlot, 0, 116, 26) {
			@Override
			public boolean mayPickup(Player player) {
				return canTakeStackFromOutput(player);
			}

			@Override
			public void onTake(Player player, ItemStack stack) {
				OnTakeResult result = handleOnTake(player, stack);
				if (result.getResult() != InteractionResult.SUCCESS) {
					super.onTake(player, stack);
				} else {
					// SUCCESS overrides skip matrix drain in super.onTake; still fire ItemCraftedEvent / manual grant
					ensureCraftedAmount(stack);
					checkTakeAchievements(stack);
				}
				updateRecipes();
				updateSelectedRecipe();
			}
		};

		slots.add(craftingSlot);

		Slot slot = new SlotItemHandler(craftingRecipeMemory.bookSlot, 0, 8, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return ItemResearchBook.getResearcherName(stack) != null;
			}

			@Override
			public void setChanged() {
				super.setChanged();
				updateRecipes();
				updateSelectedRecipe();
			}
		};
		slots.add(slot);

		for (int y1 = 0; y1 < 3; y1++) {
			int y2 = y1 * 18 + 8;
			for (int x1 = 0; x1 < 3; x1++) {
				int x2 = x1 * 18 + 62;
				int slotNum = y1 * 3 + x1;
				slot = new Slot(inventory, slotNum, x2, y2) {
					@Override
					public void setChanged() {
						super.setChanged();
						if (!isOpening) {
							updateRecipes();
							updateSelectedRecipe();
						}
					}
				};
				slots.add(slot);
			}
		}

		updateRecipes();
		updateSelectedRecipe();
	}

	protected boolean canTakeStackFromOutput(Player player) {
		return false;
	}

	protected OnTakeResult handleOnTake(Player player, ItemStack stack) {
		return new OnTakeResult(InteractionResult.PASS, stack);
	}

	private void updateRecipes() {
		recipes = AWCraftingManager.findMatchingRecipes(craftingRecipeMemory.craftMatrix, world, craftingRecipeMemory.getCrafterName());
		recipes.sort(Comparator.comparing(r -> r.getRegistryName().toString()));
		updateSelectedIndex();
	}

	private void updateSelectedIndex() {
		RecipeResourceLocation current = craftingRecipeMemory.getRecipe().getRegistryName();
		int index = -1;
		for (int i = 0; i < recipes.size(); i++) {
			if (recipes.get(i).getRegistryName().equals(current)) {
				index = i;
				break;
			}
		}
		if (index >= 0) {
			setSelectedRecipeIndex(index);
		} else {
			setSelectedRecipeIndex(recipes.isEmpty() ? -1 : 0);
		}
	}

	public void nextRecipe() {
		if (recipes.size() > 1) {
			setSelectedRecipeIndex(selectedRecipeIndex + 1 < recipes.size() ? selectedRecipeIndex + 1 : 0);
			updateSelectedRecipe();
			updateServer();
		}
	}

	public void previousRecipe() {
		if (recipes.size() > 1) {
			setSelectedRecipeIndex(selectedRecipeIndex - 1 >= 0 ? selectedRecipeIndex - 1 : recipes.size() - 1);
			updateSelectedRecipe();
			updateServer();
		}
	}

	private void setSelectedRecipeIndex(int newIndex) {
		if (selectedRecipeIndex != newIndex) {
			updatePending = true;
		}
		selectedRecipeIndex = newIndex;
	}

	private boolean isUpdatePending() {
		return updatePending;
	}

	private void updateSelectedRecipe() {
		if (isInRecipeUpdateCooldown()) {
			return;
		}

		if (selectedRecipeIndex == -1) {
			craftingRecipeMemory.setRecipe(NoRecipeWrapper.INSTANCE);
		} else {
			craftingRecipeMemory.setRecipe(recipes.get(selectedRecipeIndex));
		}
	}

	private void updateServer() {
		if (isUpdatePending()) {
			updatePending = false;
			CompoundTag data = new CompoundTag();
			data.putString(RECIPE_TAG, craftingRecipeMemory.getRecipe().getRegistryName().toString());
			PacketGui.sendToServer(data);
		}
	}

	public List<ICraftingRecipe> getRecipes() {
		return recipes;
	}

	public void setRecipe(ICraftingRecipe recipe, boolean forceSet) {
		if (forceSet || (!isInRecipeUpdateCooldown() && recipes.stream().anyMatch(r -> r.getRegistryName().equals(recipe.getRegistryName())))) {
			craftingRecipeMemory.setRecipe(recipe);
			updateSelectedIndex();
		}
	}

	private boolean isInRecipeUpdateCooldown() {
		if (!world.isClientSide) {
			return false;
		}

		if (recipeUpdateCooldown && world.getGameTime() > cooldownTime) {
			recipeUpdateCooldown = false;
		}
		return recipeUpdateCooldown;
	}

	public void handleRecipeUpdate(CompoundTag tag) {
		if (tag.contains(RECIPE_TAG)) {
			setRecipe(AWCraftingManager.getRecipe(RecipeResourceLocation.deserialize(tag.getString(RECIPE_TAG)), world), tag.getBoolean(FORCE_SET_TAG));
			updateSelectedIndex();

			if (world.isClientSide && tag.contains(FORCE_SET_TAG)) {
				recipeUpdateCooldown = true;
				cooldownTime = world.getGameTime() + 20;
			} else {
				updateClients(tag.getString(RECIPE_TAG));
			}
		}
	}

	private void updateClients(String recipeRegistryName) {
		updateClients(recipeRegistryName, false);
	}

	private void updateClients(String recipeRegistryName, boolean cooldown) {
		if (!world.isClientSide && isUpdatePending() && player instanceof ServerPlayer serverPlayer) {
			CompoundTag data = new CompoundTag();
			data.putString(RECIPE_TAG, recipeRegistryName);
			if (cooldown) {
				data.putBoolean(FORCE_SET_TAG, true);
			}
			PacketGui.sendToPlayer(serverPlayer, data);
		}
	}

	public void updateClients() {
		updateClients(craftingRecipeMemory.getRecipe().getRegistryName().toString(), true);
	}

	public void setUpdatePending() {
		updatePending = true;
	}

	public void setOpening(boolean opening) {
		isOpening = opening;
	}

	public class OnTakeResult {
		private final InteractionResult result;
		private final ItemStack stack;

		public OnTakeResult(InteractionResult result, ItemStack stack) {
			this.result = result;
			this.stack = stack;
		}

		public InteractionResult getResult() {
			return result;
		}

		public ItemStack getStack() {
			return stack;
		}
	}

	@Nullable
	public String getCrafterName() {
		return craftingRecipeMemory.getCrafterName();
	}
}
