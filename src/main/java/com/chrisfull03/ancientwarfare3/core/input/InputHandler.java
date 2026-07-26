package com.chrisfull03.ancientwarfare3.core.input;

import com.chrisfull03.ancientwarfare3.core.input.IItemKeyInterface.ItemAltFunction;
import com.chrisfull03.ancientwarfare3.core.network.PacketItemMouseScroll;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Client alt-item keybinds (AW2 {@code InputHandler} port).
 * Defaults: Z/X/C/V/B for ALT_FUNCTION_1..5.
 */
@OnlyIn(Dist.CLIENT)
public final class InputHandler {
	private static final String CATEGORY = "keybind.category.awCore";

	public static final Lazy<KeyMapping> ALT_ITEM_USE_1 = Lazy.of(() -> new KeyMapping(
			"keybind.awCore.alt.item.use.1",
			ItemKeyConflictContext.INSTANCE,
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_Z,
			CATEGORY));
	public static final Lazy<KeyMapping> ALT_ITEM_USE_2 = Lazy.of(() -> new KeyMapping(
			"keybind.awCore.alt.item.use.2",
			ItemKeyConflictContext.INSTANCE,
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_X,
			CATEGORY));
	public static final Lazy<KeyMapping> ALT_ITEM_USE_3 = Lazy.of(() -> new KeyMapping(
			"keybind.awCore.alt.item.use.3",
			ItemKeyConflictContext.INSTANCE,
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_C,
			CATEGORY));
	public static final Lazy<KeyMapping> ALT_ITEM_USE_4 = Lazy.of(() -> new KeyMapping(
			"keybind.awCore.alt.item.use.4",
			ItemKeyConflictContext.INSTANCE,
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_V,
			CATEGORY));
	public static final Lazy<KeyMapping> ALT_ITEM_USE_5 = Lazy.of(() -> new KeyMapping(
			"keybind.awCore.alt.item.use.5",
			ItemKeyConflictContext.INSTANCE,
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_B,
			CATEGORY));

	private static final Set<InputCallbackDispatcher> keybindingCallbacks = new HashSet<>();
	private static boolean callbacksInitialized;

	private InputHandler() {
	}

	public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(ALT_ITEM_USE_1.get());
		event.register(ALT_ITEM_USE_2.get());
		event.register(ALT_ITEM_USE_3.get());
		event.register(ALT_ITEM_USE_4.get());
		event.register(ALT_ITEM_USE_5.get());
		initCallbacks();
	}

	private static void initCallbacks() {
		if (callbacksInitialized) {
			return;
		}
		callbacksInitialized = true;
		registerCallBack(ALT_ITEM_USE_1.get(), new ItemInputCallback(ItemAltFunction.ALT_FUNCTION_1));
		registerCallBack(ALT_ITEM_USE_2.get(), new ItemInputCallback(ItemAltFunction.ALT_FUNCTION_2));
		registerCallBack(ALT_ITEM_USE_3.get(), new ItemInputCallback(ItemAltFunction.ALT_FUNCTION_3));
		registerCallBack(ALT_ITEM_USE_4.get(), new ItemInputCallback(ItemAltFunction.ALT_FUNCTION_4));
		registerCallBack(ALT_ITEM_USE_5.get(), new ItemInputCallback(ItemAltFunction.ALT_FUNCTION_5));
	}

	public static void registerCallBack(KeyMapping keyBinding, IInputCallback callback) {
		Predicate<InputCallbackDispatcher> matchingKeyBinding = d -> d.getKeyBinding().equals(keyBinding);
		if (keybindingCallbacks.stream().anyMatch(matchingKeyBinding)) {
			keybindingCallbacks.stream().filter(matchingKeyBinding).findFirst().ifPresent(d -> d.addInputCallback(callback));
		} else {
			keybindingCallbacks.add(new InputCallbackDispatcher(keyBinding, callback));
		}
	}

	public static Component altItemUse1KeyMessage() {
		return ALT_ITEM_USE_1.get().getTranslatedKeyMessage();
	}

	public static void onClientTick(ClientTickEvent.Post event) {
		for (InputCallbackDispatcher dispatcher : keybindingCallbacks) {
			while (dispatcher.getKeyBinding().consumeClick()) {
				dispatcher.onKeyPressed();
			}
		}
	}

	public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
		Player player = Minecraft.getInstance().player;
		if (player == null || !player.isShiftKeyDown() || event.getScrollDeltaY() == 0) {
			return;
		}
		ItemStack stack = player.getMainHandItem();
		Item item = stack.getItem();
		if (!(item instanceof IScrollableItem scrollable)) {
			return;
		}
		boolean scrollUp = event.getScrollDeltaY() > 0;
		if (scrollUp) {
			if (scrollable.onScrollUp(player.level(), player, stack)) {
				PacketItemMouseScroll.sendToServer(true);
			}
		} else if (scrollable.onScrollDown(player.level(), player, stack)) {
			PacketItemMouseScroll.sendToServer(false);
		}
		event.setCanceled(true);
	}
}
