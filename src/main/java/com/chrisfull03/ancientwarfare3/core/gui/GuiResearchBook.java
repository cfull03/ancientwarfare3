package com.chrisfull03.ancientwarfare3.core.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchBook;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class GuiResearchBook extends AbstractContainerScreen<ContainerResearchBook> {
	private static final ResourceLocation TEXTURE =
			ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

	private final List<AbstractWidget> goalWidgets = new ArrayList<>();
	private int scroll;

	public GuiResearchBook(ContainerResearchBook menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 176;
		this.imageHeight = 222;
	}

	@Override
	protected void init() {
		super.init();
		rebuildList();
		addRenderableWidget(Button.builder(Component.literal("▲"), b -> {
			scroll = Math.max(0, scroll - 1);
			rebuildList();
		}).bounds(leftPos + imageWidth - 22, topPos + 16, 14, 14).build());
		addRenderableWidget(Button.builder(Component.literal("▼"), b -> {
			scroll++;
			rebuildList();
		}).bounds(leftPos + imageWidth - 22, topPos + 100, 14, 14).build());
	}

	private void rebuildList() {
		goalWidgets.forEach(this::removeWidget);
		goalWidgets.clear();

		String researcher = null;
		ItemStack held = menu.player.getMainHandItem();
		if (held.getItem() instanceof ItemResearchBook) {
			researcher = ItemResearchBook.getResearcherName(held);
		}
		if (researcher == null) {
			held = menu.player.getOffhandItem();
			if (held.getItem() instanceof ItemResearchBook) {
				researcher = ItemResearchBook.getResearcherName(held);
			}
		}
		if (researcher == null) {
			researcher = menu.player.getGameProfile().getName();
		}

		Set<String> completed = ResearchTracker.INSTANCE.getCompletedResearchFor(minecraft.level, researcher);
		Set<String> researchable = ResearchTracker.INSTANCE.getResearchableGoals(minecraft.level, researcher);
		List<ResearchGoal> goals = new ArrayList<>(ResearchRegistry.getAllResearchGoals());
		goals.sort(Comparator.comparing(ResearchGoal::getName));

		int maxScroll = Math.max(0, goals.size() - 8);
		scroll = Math.min(scroll, maxScroll);

		int y = topPos + 18;
		for (int i = scroll; i < goals.size() && i < scroll + 8; i++) {
			ResearchGoal goal = goals.get(i);
			String status;
			int color;
			if (completed.contains(goal.getName())) {
				status = "✓";
				color = 0xFF2E7D32;
			} else if (researchable.contains(goal.getName())) {
				status = "○";
				color = 0xFFF9A825;
			} else {
				status = "×";
				color = 0xFFC62828;
			}
			Component label = Component.literal(status + " ").append(Component.translatable(goal.getUnlocalizedName()));
			GoalLabel widget = new GoalLabel(leftPos + 8, y, 140, 12, label, color);
			goalWidgets.add(widget);
			addRenderableWidget(widget);
			y += 12;
		}
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, 6 * 18 + 17);
		graphics.blit(TEXTURE, leftPos, topPos + 6 * 18 + 17, 0, 126, imageWidth, 96);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(font, title, 8, 6, 0x404040, false);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	private static final class GoalLabel extends AbstractWidget {
		private final int color;

		private GoalLabel(int x, int y, int w, int h, Component message, int color) {
			super(x, y, w, h, message);
			this.color = color;
			this.active = false;
		}

		@Override
		protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
			graphics.drawString(net.minecraft.client.Minecraft.getInstance().font, getMessage(), getX(), getY() + 2, color, false);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
	}
}
