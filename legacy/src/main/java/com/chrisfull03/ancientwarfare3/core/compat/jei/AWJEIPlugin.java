package com.chrisfull03.ancientwarfare3.core.compat.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IJeiHelpers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.ISubtypeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.IIngredientBlacklist;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import mezz.jei.api.recipe.transfer.IRecipeTransferRegistry;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWarehouseCraftingStation;
import com.chrisfull03.ancientwarfare3.automation.container.ContainerWorksiteAutoCrafting;
import com.chrisfull03.ancientwarfare3.automation.init.AWAutomationBlocks;
import com.chrisfull03.ancientwarfare3.core.container.ContainerEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.container.ICraftingContainer;
import com.chrisfull03.ancientwarfare3.core.crafting.AWCraftingManager;
import com.chrisfull03.ancientwarfare3.core.crafting.ShapedResearchRecipe;
import com.chrisfull03.ancientwarfare3.core.crafting.ShapelessResearchRecipe;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreBlocks;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCItems;
import com.chrisfull03.ancientwarfare3.structure.init.AWStructureBlocks;
import com.chrisfull03.ancientwarfare3.structure.init.AWStructureItems;
import com.chrisfull03.ancientwarfare3.vehicle.init.AWVehicleItems;
import com.chrisfull03.ancientwarfare3.vehicle.registry.AmmoRegistry;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.stream.Collectors;

@JEIPlugin
public class AWJEIPlugin implements IModPlugin {
	@Override
	public void registerItemSubtypes(@Nonnull ISubtypeRegistry subtypeRegistry) {
		subtypeRegistry.useNbtForSubtypes(AWNPCItems.NPC_SPAWNER);
		subtypeRegistry.useNbtForSubtypes(Item.getItemFromBlock(AWStructureBlocks.FIRE_PIT));
		subtypeRegistry.useNbtForSubtypes(AWNPCItems.COIN);
		subtypeRegistry.useNbtForSubtypes(AWStructureItems.TOTEM_PART);
		//noinspection ConstantConditions
		subtypeRegistry.registerSubtypeInterpreter(AWVehicleItems.SPAWNER, itemStack -> Integer.toString(itemStack.getMetadata()) + ":" + (itemStack.hasTagCompound() ? itemStack.getTagCompound().toString() : ""));
	}

	@Override
	public void registerCategories(@Nonnull IRecipeCategoryRegistration registry) {
		IGuiHelper guiHelper = registry.getJeiHelpers().getGuiHelper();

		registry.addRecipeCategories(new ShapedResearchRecipeCategory(guiHelper));
		registry.addRecipeCategories(new ShapelessResearchRecipeCategory(guiHelper));
	}

	@Override
	public void register(IModRegistry registry) {
		List<ResearchRecipeWrapper> shapedResearchRecipes = AWCraftingManager.getRecipes().stream().filter(r -> r instanceof ShapedResearchRecipe).map(r -> new ShapedResearchRecipeWrapper(registry.getJeiHelpers(), (ShapedResearchRecipe) r)).collect(Collectors.toList());
		registry.addRecipes(shapedResearchRecipes, ShapedResearchRecipeCategory.UID);

		List<ResearchRecipeWrapper> shapelessResearchRecipes = AWCraftingManager.getRecipes().stream().filter(r -> r instanceof ShapelessResearchRecipe).map(r -> new ResearchRecipeWrapper<>(registry.getJeiHelpers().getStackHelper(), r)).collect(Collectors.toList());
		registry.addRecipes(shapelessResearchRecipes, ShapelessResearchRecipeCategory.UID);

		IRecipeTransferRegistry transferRegistry = registry.getRecipeTransferRegistry();

		if (!shapedResearchRecipes.isEmpty()) {
			registerMultiRecipeTransferHandler(ContainerWorksiteAutoCrafting.class, ShapedResearchRecipeCategory.UID, transferRegistry, registry.getJeiHelpers());
			registerMultiRecipeTransferHandler(ContainerWarehouseCraftingStation.class, ShapedResearchRecipeCategory.UID, transferRegistry, registry.getJeiHelpers());
			registerMultiRecipeTransferHandler(ContainerEngineeringStation.class, ShapedResearchRecipeCategory.UID, transferRegistry, registry.getJeiHelpers());

			registry.addRecipeCatalyst(new ItemStack(AWAutomationBlocks.AUTO_CRAFTING), ShapedResearchRecipeCategory.UID);
			registry.addRecipeCatalyst(new ItemStack(AWAutomationBlocks.WAREHOUSE_CRAFTING), ShapedResearchRecipeCategory.UID);
			registry.addRecipeCatalyst(new ItemStack(AWCoreBlocks.ENGINEERING_STATION), ShapedResearchRecipeCategory.UID);
		}

		if (!shapelessResearchRecipes.isEmpty()) {
			registerMultiRecipeTransferHandler(ContainerWorksiteAutoCrafting.class, ShapelessResearchRecipeCategory.UID, transferRegistry, registry.getJeiHelpers());
			registerMultiRecipeTransferHandler(ContainerWarehouseCraftingStation.class, ShapelessResearchRecipeCategory.UID, transferRegistry, registry.getJeiHelpers());
			registerMultiRecipeTransferHandler(ContainerEngineeringStation.class, ShapelessResearchRecipeCategory.UID, transferRegistry, registry.getJeiHelpers());

			registry.addRecipeCatalyst(new ItemStack(AWAutomationBlocks.AUTO_CRAFTING), ShapelessResearchRecipeCategory.UID);
			registry.addRecipeCatalyst(new ItemStack(AWAutomationBlocks.WAREHOUSE_CRAFTING), ShapelessResearchRecipeCategory.UID);
			registry.addRecipeCatalyst(new ItemStack(AWCoreBlocks.ENGINEERING_STATION), ShapelessResearchRecipeCategory.UID);
		}

		registerMultiRecipeTransferHandler(ContainerWorksiteAutoCrafting.class, VanillaRecipeCategoryUid.CRAFTING, transferRegistry, registry.getJeiHelpers());
		registerMultiRecipeTransferHandler(ContainerWarehouseCraftingStation.class, VanillaRecipeCategoryUid.CRAFTING, transferRegistry, registry.getJeiHelpers());
		registerMultiRecipeTransferHandler(ContainerEngineeringStation.class, VanillaRecipeCategoryUid.CRAFTING, transferRegistry, registry.getJeiHelpers());

		registry.addRecipeCatalyst(new ItemStack(AWAutomationBlocks.AUTO_CRAFTING), VanillaRecipeCategoryUid.CRAFTING);
		registry.addRecipeCatalyst(new ItemStack(AWAutomationBlocks.WAREHOUSE_CRAFTING), VanillaRecipeCategoryUid.CRAFTING);
		registry.addRecipeCatalyst(new ItemStack(AWCoreBlocks.ENGINEERING_STATION), VanillaRecipeCategoryUid.CRAFTING);
	}

	private <C extends Container & ICraftingContainer> void registerMultiRecipeTransferHandler(Class<C> containerClass, String recipeCategoryUid, IRecipeTransferRegistry transferRegistry, IJeiHelpers jeiHelpers) {
		MultiRecipeTransferHandler<C> handler = new MultiRecipeTransferHandler<>(containerClass, jeiHelpers.recipeTransferHandlerHelper());
		transferRegistry.addRecipeTransferHandler(handler, recipeCategoryUid);
	}
}
