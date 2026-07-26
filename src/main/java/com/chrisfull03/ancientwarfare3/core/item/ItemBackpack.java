package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.container.ContainerBackpack;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreDataComponents;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

/**
 * Portable backpack (AW2 {@code ItemBackpack}). Size meta 0–3 maps to 9/18/27/36 slots
 * via {@link AWCoreDataComponents#BACKPACK_SIZE}.
 */
public class ItemBackpack extends Item {
	public static final int MIN_SIZE = 0;
	public static final int MAX_SIZE = 3;

	public ItemBackpack() {
		super(new Properties().stacksTo(1));
	}

	/** AW2 damage/meta 0–3. */
	public static int getSizeIndex(ItemStack stack) {
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackpack)) {
			return MIN_SIZE;
		}
		Integer size = stack.get(AWCoreDataComponents.BACKPACK_SIZE.get());
		return size == null ? MIN_SIZE : Mth.clamp(size, MIN_SIZE, MAX_SIZE);
	}

	public static void setSizeIndex(ItemStack stack, int sizeIndex) {
		stack.set(AWCoreDataComponents.BACKPACK_SIZE.get(), Mth.clamp(sizeIndex, MIN_SIZE, MAX_SIZE));
	}

	public static int getSlotCount(ItemStack stack) {
		return (getSizeIndex(stack) + 1) * 9;
	}

	public static ItemStack create(int sizeIndex) {
		ItemStack stack = new ItemStack(AWCoreItems.BACKPACK.get());
		setSizeIndex(stack, sizeIndex);
		return stack;
	}

	public static void addAllSizes(Consumer<ItemStack> output) {
		for (int i = MIN_SIZE; i <= MAX_SIZE; i++) {
			output.accept(create(i));
		}
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable("item.backpack." + getSizeIndex(stack) + ".name");
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("guistrings.core.backpack.size", getSlotCount(stack)));
		tooltip.add(Component.translatable("guistrings.core.backpack.click_to_open"));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.openMenu(
					new SimpleMenuProvider(
							(id, inv, p) -> new ContainerBackpack(id, inv, hand),
							getName(stack)),
					buf -> buf.writeEnum(hand));
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
