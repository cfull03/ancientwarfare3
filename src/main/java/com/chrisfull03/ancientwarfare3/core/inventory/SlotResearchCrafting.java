package com.chrisfull03.ancientwarfare3.core.inventory;

import com.chrisfull03.ancientwarfare3.core.crafting.ICraftingRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.IIngredientCount;
import com.chrisfull03.ancientwarfare3.core.tile.CraftingRecipeMemory;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom result slot: vanilla ResultSlot only understands CraftingRecipe remaining items;
 * research / custom ingredients need this path. Engineering station overrides take handling
 * so the template matrix is not drained as materials.
 */
public class SlotResearchCrafting extends Slot {
	private final CraftingContainer craftMatrix;
	private final Player player;
	private int amountCrafted;
	private final CraftingRecipeMemory craftingRecipeMemory;

	public SlotResearchCrafting(Player player, CraftingRecipeMemory craftingRecipeMemory, CraftingContainer craftingInventory, Container inventory, int slotIndex, int xPosition, int yPosition) {
		super(inventory, slotIndex, xPosition, yPosition);
		this.player = player;
		this.craftMatrix = craftingInventory;
		this.craftingRecipeMemory = craftingRecipeMemory;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return false;
	}

	@Override
	public ItemStack remove(int amount) {
		if (hasItem()) {
			amountCrafted += Math.min(amount, getItem().getCount());
		}
		return super.remove(amount);
	}

	@Override
	protected void onQuickCraft(ItemStack stack, int amount) {
		amountCrafted += amount;
		checkTakeAchievements(stack);
	}

	@Override
	protected void onSwapCraft(int amount) {
		amountCrafted += amount;
	}

	/**
	 * Engineering / warehouse SUCCESS take paths skip {@link #onTake} matrix drain but still need craft events.
	 * Ensures {@link #amountCrafted} is set so {@link #checkTakeAchievements} fires.
	 */
	protected void ensureCraftedAmount(ItemStack stack) {
		if (amountCrafted <= 0 && !stack.isEmpty()) {
			amountCrafted = stack.getCount();
		}
	}

	@Override
	protected void checkTakeAchievements(ItemStack stack) {
		if (amountCrafted > 0) {
			stack.onCraftedBy(player.level(), player, amountCrafted);
			EventHooks.firePlayerCraftingEvent(player, stack, craftMatrix);
		}
		amountCrafted = 0;
		if (container instanceof RecipeCraftingHolder holder) {
			holder.awardUsedRecipes(player, craftMatrix.getItems());
		}
	}

	@Override
	public void onTake(Player thePlayer, ItemStack stack) {
		checkTakeAchievements(stack);

		ICraftingRecipe recipe = craftingRecipeMemory.getRecipe();

		CommonHooks.setCraftingPlayer(thePlayer);
		NonNullList<ItemStack> remaining = recipe.getRemainingItems(craftMatrix, thePlayer.level());
		CommonHooks.setCraftingPlayer(null);

		List<Integer> usedIngredients = new ArrayList<>();
		for (int i = 0; i < remaining.size(); ++i) {
			ItemStack itemstack = this.craftMatrix.getItem(i);
			ItemStack itemstack1 = remaining.get(i);
			if (!itemstack.isEmpty()) {
				NonNullList<Ingredient> ingredients = recipe.getIngredients();
				ItemStack finalStack = itemstack;
				Ingredient ingredient = ingredients.stream()
						.filter(in -> !usedIngredients.contains(ingredients.indexOf(in)) && in.test(finalStack))
						.findFirst()
						.orElse(Ingredient.EMPTY);
				usedIngredients.add(ingredients.indexOf(ingredient));
				int count = ingredient.getCustomIngredient() instanceof IIngredientCount counted ? counted.getCount() : 1;
				craftMatrix.removeItem(i, count);
				itemstack = this.craftMatrix.getItem(i);
			}
			if (!itemstack1.isEmpty()) {
				if (itemstack.isEmpty()) {
					this.craftMatrix.setItem(i, itemstack1);
				} else if (ItemStack.isSameItemSameComponents(itemstack, itemstack1)) {
					itemstack1.grow(itemstack.getCount());
					this.craftMatrix.setItem(i, itemstack1);
				} else if (!this.player.getInventory().add(itemstack1)) {
					this.player.drop(itemstack1, false);
				}
			}
		}
	}
}
