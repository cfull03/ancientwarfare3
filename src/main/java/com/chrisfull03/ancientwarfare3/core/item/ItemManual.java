package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.container.ContainerManual;
import com.chrisfull03.ancientwarfare3.core.gamedata.WorldData;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.List;

public class ItemManual extends Item {
	public ItemManual() {
		super(new Properties().stacksTo(1));
		NeoForge.EVENT_BUS.addListener(this::handlePlayerFirstAWCraft);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.manual.tooltip"));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.openMenu(new SimpleMenuProvider(
					(id, inv, p) -> new ContainerManual(id, inv),
					Component.translatable("item.ancientwarfare.manual")
			));
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	private void handlePlayerFirstAWCraft(PlayerEvent.ItemCraftedEvent evt) {
		Player player = evt.getEntity();
		if (player.level().isClientSide || !(player.level() instanceof ServerLevel serverLevel)) {
			return;
		}

		Item item = evt.getCrafting().getItem();
		if (item == AWCoreItems.MANUAL.get()) {
			return;
		}
		ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
		if (key == null || !key.getNamespace().startsWith("ancientwarfare")) {
			return;
		}

		WorldData data = WorldData.get(serverLevel);
		if (!data.wasPlayerGivenManual(player)) {
			ItemEntity manualDrop = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(),
					new ItemStack(AWCoreItems.MANUAL.get()));
			manualDrop.setPickUpDelay(0);
			player.level().addFreshEntity(manualDrop);
			data.addPlayerThatWasGivenManual(player);
		}
	}
}
