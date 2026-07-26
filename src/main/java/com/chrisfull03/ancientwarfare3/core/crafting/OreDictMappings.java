package com.chrisfull03.ancientwarfare3.core.crafting;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/**
 * Maps legacy Forge ore dictionary names used by AW2 research recipes to modern ingredients/tags.
 */
public final class OreDictMappings {
	private OreDictMappings() {
	}

	@Nullable
	public static Ingredient toIngredient(String ore) {
		TagKey<Item> tag = toTag(ore);
		if (tag != null) {
			return Ingredient.of(tag);
		}
		return switch (ore) {
			case "workbench" -> Ingredient.of(Items.CRAFTING_TABLE);
			case "blockCactus" -> Ingredient.of(Items.CACTUS);
			case "torch" -> Ingredient.of(Items.TORCH, Items.SOUL_TORCH);
			case "sand" -> Ingredient.of(Items.SAND, Items.RED_SAND);
			case "netherrack" -> Ingredient.of(Items.NETHERRACK);
			case "cropWheat" -> Ingredient.of(Items.WHEAT);
			case "gemEmerald" -> Ingredient.of(Items.EMERALD);
			case "sugarcane" -> Ingredient.of(Items.SUGAR_CANE);
			case "treeSapling" -> Ingredient.of(ItemTags.SAPLINGS);
			case "slabWood" -> Ingredient.of(ItemTags.WOODEN_SLABS);
			case "stairWood" -> Ingredient.of(ItemTags.WOODEN_STAIRS);
			default -> null;
		};
	}

	/**
	 * Tag mapping used by research goals and recipes. Returns null when the ore maps to a single item
	 * (use {@link #toIngredient(String)} instead) or is unknown.
	 */
	@Nullable
	public static TagKey<Item> toTag(String ore) {
		return switch (ore) {
			case "stickWood" -> Tags.Items.RODS_WOODEN;
			case "plankWood" -> ItemTags.PLANKS;
			case "logWood" -> ItemTags.LOGS;
			case "ingotIron" -> Tags.Items.INGOTS_IRON;
			case "ingotGold" -> Tags.Items.INGOTS_GOLD;
			case "ingotSteel" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "ingots/steel"));
			case "gearWood" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "gears/wooden"));
			case "gearIron" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "gears/iron"));
			case "gearSteel" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "gears/steel"));
			case "bearingWood" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "bearings/wooden"));
			case "bearingIron" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "bearings/iron"));
			case "bearingSteel" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "bearings/steel"));
			case "shaftWood" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "shafts/wooden"));
			case "shaftIron" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "shafts/iron"));
			case "shaftSteel" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "shafts/steel"));
			case "foodBundle" -> TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("ancientwarfare", "food_bundles"));
			case "gemDiamond" -> Tags.Items.GEMS_DIAMOND;
			case "dustRedstone" -> Tags.Items.DUSTS_REDSTONE;
			case "stone" -> Tags.Items.STONES;
			case "cobblestone" -> Tags.Items.COBBLESTONES;
			case "chest" -> Tags.Items.CHESTS_WOODEN;
			case "paneGlass" -> Tags.Items.GLASS_PANES;
			case "fenceWood" -> Tags.Items.FENCES_WOODEN;
			case "string" -> Tags.Items.STRINGS;
			case "obsidian" -> Tags.Items.OBSIDIANS;
			case "enderpearl" -> Tags.Items.ENDER_PEARLS;
			case "leather" -> Tags.Items.LEATHERS;
			case "feather" -> Tags.Items.FEATHERS;
			case "gunpowder" -> Tags.Items.GUNPOWDERS;
			case "paper" -> TagKey.create(Registries.ITEM, ResourceLocation.parse("c:papers"));
			case "dyeRed" -> Tags.Items.DYES_RED;
			case "dyeGreen" -> Tags.Items.DYES_GREEN;
			case "dyeBlack" -> Tags.Items.DYES_BLACK;
			case "dyeGray" -> Tags.Items.DYES_GRAY;
			case "dyeLightGray" -> Tags.Items.DYES_LIGHT_GRAY;
			case "dyeYellow" -> Tags.Items.DYES_YELLOW;
			case "dyeBlue" -> Tags.Items.DYES_BLUE;
			case "dyeWhite" -> Tags.Items.DYES_WHITE;
			case "dyeOrange" -> Tags.Items.DYES_ORANGE;
			case "dyePink" -> Tags.Items.DYES_PINK;
			case "dyeLime" -> Tags.Items.DYES_LIME;
			case "dyeCyan" -> Tags.Items.DYES_CYAN;
			case "dyePurple" -> Tags.Items.DYES_PURPLE;
			case "dyeBrown" -> Tags.Items.DYES_BROWN;
			case "dyeMagenta" -> Tags.Items.DYES_MAGENTA;
			case "dyeLightBlue" -> Tags.Items.DYES_LIGHT_BLUE;
			default -> null;
		};
	}
}
