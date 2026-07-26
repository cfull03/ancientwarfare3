package com.chrisfull03.ancientwarfare3.core.item;

import com.chrisfull03.ancientwarfare3.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

/**
 * AW2 quill port: injects research energy into RESEARCH worksites (research station).
 */
public class ItemQuill extends TieredItem {
	public ItemQuill(Tier tier) {
		super(tier, new Properties().attributes(SwordItem.createAttributes(tier, 1.0F, -3.0F)));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("guistrings.core.quill.work_mode"));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hit = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.NONE);
		if (hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}
		if (!level.isClientSide) {
			tryInjectResearch(level, player, stack, ((BlockHitResult) hit).getBlockPos());
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		if (!level.isClientSide) {
			tryInjectResearch(level, player, context.getItemInHand(), context.getClickedPos());
		}
		if (level.getBlockEntity(context.getClickedPos()) instanceof IWorkSite site
				&& site.getWorkType() == IWorkSite.WorkType.RESEARCH) {
			return InteractionResult.sidedSuccess(level.isClientSide());
		}
		return InteractionResult.PASS;
	}

	private static void tryInjectResearch(Level level, Player player, ItemStack stack, BlockPos pos) {
		if (!(level.getBlockEntity(pos) instanceof IWorkSite site)) {
			return;
		}
		if (site.getWorkType() != IWorkSite.WorkType.RESEARCH || !site.hasWork()) {
			return;
		}
		site.addEnergyFromPlayer(player);
		stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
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
