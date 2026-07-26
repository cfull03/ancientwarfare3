package com.chrisfull03.ancientwarfare3.core.gui;

import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchBook;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Checkbox;
import com.chrisfull03.ancientwarfare3.core.gui.elements.CompositeScrolled;
import com.chrisfull03.ancientwarfare3.core.gui.elements.ItemSlot;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Label;
import com.chrisfull03.ancientwarfare3.core.item.ItemResearchBook;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * AW2-styled research book GUI.
 * Research-mode list is fully ported; recipe mode will return when crafting recipes are ported.
 */
public class GuiResearchBook extends GuiContainerBase<ContainerResearchBook> {

	private ResearchGoal selectedGoal = null;
	private CompositeScrolled area;
	private CompositeScrolled detailsArea;
	private Checkbox modeBox;

	public GuiResearchBook(ContainerResearchBook container, Inventory inv, Component title) {
		super(container, 400, 240);
	}

	@Override
	public void initElements() {
		area = new CompositeScrolled(this, 0, 40, imageWidth / 2, imageHeight - 40);
		addGuiElement(area);
		modeBox = new Checkbox(8, 8, 16, 16, "guistrings.research.research_mode") {
			@Override
			public void onToggled() {
				refreshGui();
			}
		};
		modeBox.setChecked(true);
		addGuiElement(modeBox);

		detailsArea = new CompositeScrolled(this, imageWidth / 2, 40, imageWidth / 2, imageHeight - 40);
		addGuiElement(detailsArea);
	}

	@Override
	public void setupElements() {
		area.clearElements();
		detailsArea.clearElements();
		modeBox.setChecked(true);
		addResearchModeControls();
	}

	private String researcherName() {
		ItemStack held = menu.player.getMainHandItem();
		String name = ItemResearchBook.getResearcherName(held);
		if (name == null) {
			name = ItemResearchBook.getResearcherName(menu.player.getOffhandItem());
		}
		if (name == null) {
			name = menu.player.getGameProfile().getName();
		}
		return name;
	}

	private void addResearchModeControls() {
		List<ResearchGoal> goals = new ArrayList<>(ResearchRegistry.getAllResearchGoals());
		goals.sort(Comparator.comparing(g -> I18n.get(g.getUnlocalizedName())));
		String researcher = researcherName();
		Set<String> completed = ResearchTracker.INSTANCE.getCompletedResearchFor(player.level(), researcher);
		Set<String> researchable = ResearchTracker.INSTANCE.getResearchableGoals(player.level(), researcher);

		int totalHeight = 8;
		for (ResearchGoal goal : goals) {
			String prefix;
			if (completed.contains(goal.getName())) {
				prefix = "§a✓ ";
			} else if (researchable.contains(goal.getName())) {
				prefix = "§e○ ";
			} else {
				prefix = "§c× ";
			}
			Button button = new Button(8, totalHeight, 160, 10, prefix + I18n.get(goal.getUnlocalizedName())) {
				@Override
				protected void onPressed() {
					selectedGoal = goal;
					refreshGui();
				}
			};
			area.addGuiElement(button);
			totalHeight += 12;
		}
		area.setAreaSize(totalHeight);

		totalHeight = 8;
		detailsArea.addGuiElement(new Button(8, totalHeight, 160, 10,
				selectedGoal == null ? "guistrings.no_selection" : selectedGoal.getUnlocalizedName()));
		totalHeight += 16;

		if (selectedGoal != null) {
			detailsArea.addGuiElement(new Label(8, totalHeight, I18n.get("guistrings.research.research_time", selectedGoal.getTotalResearchTime())));
			totalHeight += 14;
			detailsArea.addGuiElement(new Label(8, totalHeight, "guistrings.research.resources_needed"));
			totalHeight += 14;
			int i = 0;
			for (ItemStack stack : selectedGoal.getResourcesForDisplay()) {
				detailsArea.addGuiElement(new ItemSlot(8 + 18 * (i % 9), totalHeight + 18 * (i / 9), stack, this));
				i++;
			}
			if (i > 0) {
				totalHeight += 18 * (1 + (i - 1) / 9);
			}
			Set<ResearchGoal> deps = selectedGoal.getDependencies();
			if (!deps.isEmpty()) {
				detailsArea.addGuiElement(new Label(8, totalHeight, "guistrings.research.research_needed"));
				totalHeight += 14;
				for (ResearchGoal goal : deps) {
					detailsArea.addGuiElement(new Label(8, totalHeight, goal.getUnlocalizedName()));
					totalHeight += 12;
				}
			}
		}
		detailsArea.setAreaSize(totalHeight + 8);
	}
}
