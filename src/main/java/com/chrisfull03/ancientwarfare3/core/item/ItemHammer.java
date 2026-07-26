package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.init.AWCoreDataComponents;
import com.chrisfull03.ancientwarfare3.core.input.IItemKeyInterface;
import com.chrisfull03.ancientwarfare3.core.input.InputHandler;
import com.chrisfull03.ancientwarfare3.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;

/**
 * AW2 hammer port: tiered tool with work/rotate modes.
 * Mode toggle: alt-item keybind 1 (default Z), with Shift+use as fallback.
 */
public class ItemHammer extends TieredItem implements IItemKeyInterface {
	public ItemHammer(Tier tier) {
		super(tier, new Properties().attributes(SwordItem.createAttributes(tier, 4.0F, -3.1F)));
	}

	public static boolean isWorkMode(ItemStack stack) {
		return Boolean.TRUE.equals(stack.get(AWCoreDataComponents.HAMMER_WORK_MODE.get()));
	}

	public static void setWorkMode(ItemStack stack, boolean workMode) {
		stack.set(AWCoreDataComponents.HAMMER_WORK_MODE.get(), workMode);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		Component keyName = Component.literal("Z");
		if (FMLEnvironment.dist == Dist.CLIENT) {
			keyName = InputHandler.altItemUse1KeyMessage();
		}
		tooltip.add(Component.translatable("guistrings.core.hammer.use_primary_item_key", keyName));
		if (isWorkMode(stack)) {
			tooltip.add(Component.translatable("guistrings.core.hammer.work_mode"));
		} else {
			tooltip.add(Component.translatable("guistrings.core.hammer.rotate_mode"));
		}
	}

	@Override
	public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
		return altFunction == ItemAltFunction.ALT_FUNCTION_1;
	}

	@Override
	public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
		if (altFunction != ItemAltFunction.ALT_FUNCTION_1 || player.level().isClientSide) {
			return;
		}
		toggleWorkMode(player.level(), player, stack);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.isShiftKeyDown()) {
			if (!level.isClientSide) {
				toggleWorkMode(level, player, stack);
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}

		HitResult hit = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.NONE);
		if (hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}
		BlockHitResult blockHit = (BlockHitResult) hit;
		if (!level.isClientSide) {
			applyHammerAt(level, player, stack, blockHit);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		if (player.isShiftKeyDown()) {
			if (!context.getLevel().isClientSide) {
				toggleWorkMode(context.getLevel(), player, context.getItemInHand());
			}
			return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
		}
		if (!context.getLevel().isClientSide) {
			applyHammerAt(context.getLevel(), player, context.getItemInHand(),
					new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside()));
		}
		return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
	}

	private static void toggleWorkMode(Level level, Player player, ItemStack stack) {
		boolean next = !isWorkMode(stack);
		setWorkMode(stack, next);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.3F, 0.6F);
	}

	private void applyHammerAt(Level level, Player player, ItemStack stack, BlockHitResult hit) {
		BlockPos pos = hit.getBlockPos();
		if (isWorkMode(stack)) {
			if (level.getBlockEntity(pos) instanceof IWorkSite site && site.hasWork()) {
				site.addEnergyFromPlayer(player);
				level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.2F,
						level.random.nextFloat() * 0.15F + 0.6F);
			} else if (!level.isEmptyBlock(pos)) {
				playBlockSound(level, pos, level.getBlockState(pos));
			}
		} else if (!level.isEmptyBlock(pos)) {
			BlockState state = level.getBlockState(pos);
			BlockState rotated = state.rotate(level, pos, Rotation.CLOCKWISE_90);
			if (!rotated.equals(state)) {
				level.setBlock(pos, rotated, 3);
				level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.2F,
						level.random.nextFloat() * 0.15F + 0.6F);
			} else {
				playBlockSound(level, pos, state);
			}
		}
	}

	private static void playBlockSound(Level level, BlockPos pos, BlockState state) {
		SoundType sound = state.getSoundType(level, pos, null);
		level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, sound.getVolume() * 0.5F, sound.getPitch() * 0.8F);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		return true;
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
			stack.hurtAndBreak(2, entity, EquipmentSlot.MAINHAND);
		}
		return true;
	}
}
