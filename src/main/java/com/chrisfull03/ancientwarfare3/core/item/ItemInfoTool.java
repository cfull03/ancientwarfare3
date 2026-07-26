package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.container.ContainerInfoTool;
import com.chrisfull03.ancientwarfare3.core.init.AWCoreDataComponents;
import com.chrisfull03.ancientwarfare3.core.util.BlockTools;
import com.chrisfull03.ancientwarfare3.core.util.ItemTools;
import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;
import java.util.Map;

/**
 * Creative/dev utility: dump block or item stack info (AW2 {@code ItemInfoTool}).
 * Modes: INFO (chat), JSON (chat + clipboard), LOOT_ENTRY (simplified 1.21 loot entry JSON).
 */
public class ItemInfoTool extends Item {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public ItemInfoTool() {
		super(new Properties().stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.literal(getMode(stack).getDisplayName() + " mode"));
	}

	public void printItemInfo(Player player, ItemStack infoTool, ItemStack stack) {
		switch (getMode(infoTool)) {
			case INFO -> printSimpleMessage(player, stack);
			case JSON -> printJSON(player, stack);
			case LOOT_ENTRY -> printLootEntryJSON(player, stack);
		}
	}

	private void dumpBlock(Player player, ItemStack infoTool, BlockState state, Level level, BlockPos pos) {
		switch (getMode(infoTool)) {
			case INFO -> printSimpleMessage(player, state);
			case JSON -> printJSON(player, state);
			case LOOT_ENTRY -> printLootEntryJSON(player, pickBlockStack(state, level, pos));
		}
	}

	private static ItemStack pickBlockStack(BlockState state, Level level, BlockPos pos) {
		ItemStack pick = state.getBlock().getCloneItemStack(state, null, level, pos, null);
		if (pick.isEmpty()) {
			Item item = state.getBlock().asItem();
			return item == null ? ItemStack.EMPTY : new ItemStack(item);
		}
		return pick;
	}

	private void printSimpleMessage(Player player, BlockState state) {
		player.displayClientMessage(Component.literal("Block name: "
				+ BuiltInRegistries.BLOCK.getKey(state.getBlock())), false);
		if (!state.getValues().isEmpty()) {
			player.displayClientMessage(Component.literal("Properties:"), false);
			for (Map.Entry<Property<?>, Comparable<?>> prop : state.getValues().entrySet()) {
				player.displayClientMessage(Component.literal(prop.getKey().getName() + " : " + prop.getValue()), false);
			}
		}
	}

	private void printJSON(Player player, BlockState state) {
		printAndCopyToClipboard(player, GSON.toJson(BlockTools.serializeToJson(state)));
	}

	private void printSimpleMessage(Player player, ItemStack stack) {
		player.displayClientMessage(Component.literal("Item name: "
				+ BuiltInRegistries.ITEM.getKey(stack.getItem())), false);
		player.displayClientMessage(Component.literal("Count: " + stack.getCount()), false);
		if (!stack.getComponentsPatch().isEmpty()) {
			player.displayClientMessage(Component.literal("Components: " + stack.getComponentsPatch()), false);
		}
	}

	private void printJSON(Player player, ItemStack stack) {
		printAndCopyToClipboard(player, GSON.toJson(ItemTools.serializeToJson(stack, player.level())));
	}

	private void printLootEntryJSON(Player player, ItemStack stack) {
		if (stack.isEmpty()) {
			player.displayClientMessage(Component.literal("Empty stack"), false);
			return;
		}
		JsonObject json = new JsonObject();
		json.addProperty("type", "minecraft:item");
		json.addProperty("name", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
		JsonArray functions = new JsonArray();
		JsonObject setCount = new JsonObject();
		setCount.addProperty("function", "minecraft:set_count");
		setCount.addProperty("count", stack.getCount());
		functions.add(setCount);
		if (!stack.getComponentsPatch().isEmpty()) {
			JsonElement serialized = ItemTools.serializeToJson(stack, player.level());
			if (serialized.isJsonObject() && serialized.getAsJsonObject().has("components")) {
				JsonObject setComponents = new JsonObject();
				setComponents.addProperty("function", "minecraft:set_components");
				setComponents.add("components", serialized.getAsJsonObject().get("components"));
				functions.add(setComponents);
			}
		}
		json.add("functions", functions);
		printAndCopyToClipboard(player, GSON.toJson(json));
	}

	private void printAndCopyToClipboard(Player player, String json) {
		player.displayClientMessage(Component.literal(json), false);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			ClientClipboard.copy(json);
			player.displayClientMessage(Component.literal("Copied to clipboard"), false);
		}
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		if (shouldDumpOnThisSide(level)) {
			dumpBlock(player, context.getItemInHand(), level.getBlockState(context.getClickedPos()),
					level, context.getClickedPos());
		}
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hit.getType() == HitResult.Type.BLOCK) {
			BlockHitResult blockHit = (BlockHitResult) hit;
			if (shouldDumpOnThisSide(level)) {
				dumpBlock(player, stack, level.getBlockState(blockHit.getBlockPos()),
						level, blockHit.getBlockPos());
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}

		if (player.isShiftKeyDown()) {
			if (!level.isClientSide) {
				cycleMode(stack);
				player.displayClientMessage(Component.literal(getMode(stack).getDisplayName() + " mode"), true);
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}

		if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.openMenu(
					new SimpleMenuProvider(
							(id, inv, p) -> new ContainerInfoTool(id, inv, hand),
							Component.translatable("item.ancientwarfare.info_tool")),
					buf -> buf.writeEnum(hand));
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	/**
	 * Prefer client (clipboard). On dedicated server, dump to chat so headless use still works.
	 */
	private static boolean shouldDumpOnThisSide(Level level) {
		if (level.isClientSide) {
			return true;
		}
		return FMLEnvironment.dist.isDedicatedServer();
	}

	private void cycleMode(ItemStack stack) {
		stack.set(AWCoreDataComponents.INFO_TOOL_MODE.get(), getMode(stack).cycle().name().toLowerCase());
	}

	public static Mode getMode(ItemStack stack) {
		String mode = stack.get(AWCoreDataComponents.INFO_TOOL_MODE.get());
		return mode == null ? Mode.INFO : Mode.fromString(mode);
	}

	public enum Mode {
		INFO("Info"),
		JSON("JSON"),
		LOOT_ENTRY("Loot Entry");

		private final String displayName;

		Mode(String displayName) {
			this.displayName = displayName;
		}

		private static final Map<String, Mode> NAME_MODE_MAP;

		static {
			ImmutableMap.Builder<String, Mode> builder = new ImmutableMap.Builder<>();
			for (Mode mode : Mode.values()) {
				builder.put(mode.name().toLowerCase(), mode);
			}
			NAME_MODE_MAP = builder.build();
		}

		public Mode cycle() {
			return switch (this) {
				case INFO -> JSON;
				case JSON -> LOOT_ENTRY;
				case LOOT_ENTRY -> INFO;
			};
		}

		public static Mode fromString(String mode) {
			return NAME_MODE_MAP.getOrDefault(mode.toLowerCase(), INFO);
		}

		public String getDisplayName() {
			return displayName;
		}
	}

	/** Isolates client-only clipboard access from the common item class. */
	private static final class ClientClipboard {
		private ClientClipboard() {}

		static void copy(String text) {
			net.minecraft.client.Minecraft.getInstance().keyboardHandler.setClipboard(text);
		}
	}
}
