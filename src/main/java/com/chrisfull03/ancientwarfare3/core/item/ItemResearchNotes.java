package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreDataComponents;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Research note item — grants a research goal or progress toward the current goal (AW2 parity).
 */
public class ItemResearchNotes extends Item {
	private static final String LEGACY_RESEARCH_NAME_TAG = "researchName";

	public ItemResearchNotes() {
		super(new Properties());
	}

	@Nullable
	public static String getResearchName(ItemStack stack) {
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemResearchNotes)) {
			return null;
		}
		String fromComponent = stack.get(AWCoreDataComponents.RESEARCH_NAME.get());
		if (fromComponent != null && !fromComponent.isEmpty()) {
			return fromComponent;
		}
		// Fallback for AW2 NBT / loot set_nbt → CUSTOM_DATA
		CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
		if (!data.isEmpty() && data.copyTag().contains(LEGACY_RESEARCH_NAME_TAG)) {
			String legacy = data.copyTag().getString(LEGACY_RESEARCH_NAME_TAG);
			return legacy.isEmpty() ? null : legacy;
		}
		return null;
	}

	public static void setResearchName(ItemStack stack, String researchName) {
		stack.set(AWCoreDataComponents.RESEARCH_NAME.get(), researchName);
	}

	public static ItemStack createNote(String researchName) {
		ItemStack stack = new ItemStack(AWCoreItems.RESEARCH_NOTE.get());
		setResearchName(stack, researchName);
		return stack;
	}

	public static void addNotesForAllGoals(Consumer<ItemStack> output) {
		ResearchRegistry.getAllResearchGoals().stream()
				.sorted(Comparator.comparing(ResearchGoal::getName))
				.forEach(goal -> output.accept(createNote(goal.getName())));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		String name = getResearchName(stack);
		if (name == null) {
			tooltip.add(Component.literal("corrupt_item"));
			return;
		}
		if (!ResearchRegistry.researchExists(name)) {
			tooltip.add(Component.literal("missing_goal_for_id_" + name));
			return;
		}

		tooltip.add(Component.translatable(ResearchGoal.getUnlocalizedName(name)));

		Level level = context.level();
		Player player = getClientPlayer();
		boolean known = player != null && level != null
				&& ResearchTracker.INSTANCE.hasPlayerCompleted(level, player.getGameProfile().getName(), name);
		if (known) {
			tooltip.add(Component.translatable("guistrings.research.known_research"));
			tooltip.add(Component.translatable("guistrings.research.click_to_add_progress"));
		} else {
			tooltip.add(Component.translatable("guistrings.research.unknown_research"));
			tooltip.add(Component.translatable("guistrings.research.click_to_learn"));
		}
	}

	@Nullable
	private static Player getClientPlayer() {
		if (FMLEnvironment.dist != Dist.CLIENT) {
			return null;
		}
		return net.minecraft.client.Minecraft.getInstance().player;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide) {
			String name = getResearchName(stack);
			if (name != null && ResearchRegistry.researchExists(name)) {
				String playerName = player.getGameProfile().getName();
				boolean known = ResearchTracker.INSTANCE.hasPlayerCompleted(level, playerName, name);
				if (!known) {
					if (ResearchTracker.INSTANCE.addResearchFromNotes(level, playerName, name)) {
						player.displayClientMessage(Component.translatable(
								"guistrings.research.learned_from_item",
								Component.translatable(ResearchGoal.getUnlocalizedName(name))), false);
						stack.shrink(1);
					}
				} else if (ResearchTracker.INSTANCE.addProgressFromNotes(level, playerName, name)) {
					player.displayClientMessage(Component.translatable(
							"guistrings.research.added_progress",
							Component.translatable(ResearchGoal.getUnlocalizedName(name))), false);
					stack.shrink(1);
				}
			}
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
