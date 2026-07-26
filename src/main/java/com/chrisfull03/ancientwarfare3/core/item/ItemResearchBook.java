package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchBook;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemResearchBook extends Item {
	private static final String RESEARCHER_NAME = "researcherName";

	public ItemResearchBook() {
		super(new Properties().stacksTo(1));
	}

	@Nullable
	public static String getResearcherName(ItemStack stack) {
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemResearchBook)) {
			return null;
		}
		CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
		if (data.isEmpty() || !data.copyTag().contains(RESEARCHER_NAME)) {
			return null;
		}
		return data.copyTag().getString(RESEARCHER_NAME);
	}

	public static void bindResearcher(ItemStack stack, String name) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(RESEARCHER_NAME, name));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		String name = getResearcherName(stack);
		if (name == null) {
			tooltip.add(Component.translatable("guistrings.research.researcher_name")
					.append(": ")
					.append(Component.translatable("guistrings.research.no_researcher")));
			tooltip.add(Component.translatable("guistrings.research.right_click_to_bind"));
		} else {
			tooltip.add(Component.translatable("guistrings.research.researcher_name").append(": ").append(name));
			tooltip.add(Component.translatable("guistrings.research.right_click_to_view"));
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide) {
			if (getResearcherName(stack) == null) {
				bindResearcher(stack, player.getGameProfile().getName());
				player.displayClientMessage(Component.translatable("guistrings.research.book_bound"), true);
			} else if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.openMenu(new SimpleMenuProvider(
						(id, inv, p) -> new ContainerResearchBook(id, inv),
						Component.translatable("item.ancientwarfare.research_book")
				));
			}
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
