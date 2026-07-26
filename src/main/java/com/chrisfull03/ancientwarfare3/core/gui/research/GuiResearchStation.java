package com.chrisfull03.ancientwarfare3.core.gui.research;

import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchStation;
import com.chrisfull03.ancientwarfare3.core.interfaces.IContainerGuiCallback;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class GuiResearchStation extends AbstractContainerScreen<ContainerResearchStation> implements IContainerGuiCallback {
	private static final ResourceLocation TEXTURE =
			ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

	private final List<Button> queueButtons = new ArrayList<>();

	public GuiResearchStation(ContainerResearchStation menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 176;
		this.imageHeight = 222;
	}

	@Override
	protected void init() {
		super.init();
		menu.setGui(this);
		rebuildButtons();
	}

	private void rebuildButtons() {
		queueButtons.forEach(this::removeWidget);
		queueButtons.clear();

		int x = leftPos + 8;
		int y = topPos + 20;
		addRenderableWidget(Button.builder(Component.translatable("guistrings.research.adj_inv"), b -> menu.toggleUseAdjacentInventory())
				.bounds(x + 90, y, 70, 12)
				.build());

		String researcher = menu.researcherName;
		if (researcher == null) {
			return;
		}

		int buttonY = topPos + 95;
		List<String> researchable = new ArrayList<>(ResearchTracker.INSTANCE.getResearchableGoals(minecraft.level, researcher));
		researchable.sort(String::compareTo);
		int shown = 0;
		for (String goal : researchable) {
			if (shown >= 4) {
				break;
			}
			if (menu.queuedResearch.contains(goal)) {
				continue;
			}
			ResearchGoal g = ResearchRegistry.getResearch(goal);
			Component label = Component.translatable(g != null ? g.getUnlocalizedName() : goal);
			Button button = Button.builder(Component.literal("+ ").append(label), b -> {
				menu.queueResearch(goal);
				rebuildButtons();
			}).bounds(leftPos + 98, buttonY, 70, 12).build();
			queueButtons.add(button);
			addRenderableWidget(button);
			buttonY += 13;
			shown++;
		}

		buttonY = topPos + 95;
		for (String queued : menu.queuedResearch) {
			ResearchGoal g = ResearchRegistry.getResearch(queued);
			Component label = Component.translatable(g != null ? g.getUnlocalizedName() : queued);
			Button button = Button.builder(Component.literal("- ").append(label), b -> {
				menu.dequeueResearch(queued);
				rebuildButtons();
			}).bounds(leftPos + 8, buttonY, 85, 12).build();
			queueButtons.add(button);
			addRenderableWidget(button);
			buttonY += 13;
			if (buttonY > topPos + 140) {
				break;
			}
		}
	}

	@Override
	public void containerTick() {
		super.containerTick();
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int x = leftPos;
		int y = topPos;
		graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, 6 * 18 + 17);
		graphics.blit(TEXTURE, x, y + 6 * 18 + 17, 0, 126, imageWidth, 96);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		String researcher = menu.researcherName == null
				? Component.translatable("guistrings.research.no_researcher").getString()
				: menu.researcherName;
		graphics.drawString(font, researcher, 8, 6, 0x404040, false);

		String goalLabel = Component.translatable("guistrings.research.no_research").getString();
		int total = 1;
		if (menu.currentGoal != null && !menu.currentGoal.isEmpty()) {
			ResearchGoal goal = ResearchRegistry.getResearch(menu.currentGoal);
			goalLabel = Component.translatable(goal != null ? goal.getUnlocalizedName() : menu.currentGoal).getString();
			if (goal != null) {
				total = Math.max(1, goal.getTotalResearchTime());
			}
		}
		graphics.drawString(font, Component.translatable("guistrings.research.current_goal").getString() + ":", 8, 36, 0x404040, false);
		graphics.drawString(font, goalLabel, 8, 46, 0x404040, false);

		float pct = Math.min(1.0F, (float) menu.progress / (float) total);
		int barWidth = 160;
		int barX = 8;
		int barY = 58;
		graphics.fill(barX, barY, barX + barWidth, barY + 10, 0xFF303030);
		graphics.fill(barX, barY, barX + (int) (barWidth * pct), barY + 10, 0xFF3A8F3A);
		graphics.drawString(font, menu.progress + " / " + total, barX + 2, barY + 1, 0xFFFFFF, false);

		graphics.drawString(font, Component.translatable("guistrings.research.research_queue"), 8, 84, 0x404040, false);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	public void handlePacketData(CompoundTag data) {
		rebuildButtons();
	}

	@Override
	public void refreshGui() {
		rebuildButtons();
	}
}
