package com.chrisfull03.ancientwarfare3.core.gui.research;

import com.chrisfull03.ancientwarfare3.core.block.Direction;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchBook;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchStation;
import com.chrisfull03.ancientwarfare3.core.gui.GuiContainerBase;
import com.chrisfull03.ancientwarfare3.core.gui.GuiResearchBook;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Button;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Checkbox;
import com.chrisfull03.ancientwarfare3.core.gui.elements.ItemSlot;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Label;
import com.chrisfull03.ancientwarfare3.core.gui.elements.ProgressBar;
import com.chrisfull03.ancientwarfare3.core.gui.elements.Tooltip;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * AW2-styled research station GUI (GuiContainerBase + GuiElement widgets).
 */
public class GuiResearchStation extends GuiContainerBase<ContainerResearchStation> {

	private Label researcherLabel;
	private Label researchGoalLabel;
	private ProgressBar bar;
	private Checkbox useAdjacentInventory;
	private Button info;
	private Button invDir;
	private Button invSide;
	private final ItemSlot[] layoutSlots = new ItemSlot[9];

	public GuiResearchStation(ContainerResearchStation container, Inventory inv, Component title) {
		super(container, 178, 240);
	}

	@Override
	public void initElements() {
		String name = getContainer().researcherName == null ? "guistrings.research.no_researcher" : getContainer().researcherName;
		researcherLabel = new Label(8, 8, name);
		addGuiElement(researcherLabel);

		name = "guistrings.research.no_research";
		String researchName = getContainer().currentGoal;
		if (researchName != null && !researchName.isEmpty()) {
			ResearchGoal g = ResearchRegistry.getResearch(researchName);
			if (g != null) {
				name = g.getUnlocalizedName();
			}
		}
		researchGoalLabel = new Label(80, 8 + 18 * 2, name);
		addGuiElement(researchGoalLabel);
		addGuiElement(new Label(8, 8 + 18 * 2, "guistrings.research.current_goal"));

		bar = new ProgressBar(70, 8 + 18 * 2 + 12, 178 - 70 - 8, 12);
		addGuiElement(bar);

		Button button = new Button(178 - 8 - 110, 8 + 12 + 4, 110, 12, "guistrings.research.research_queue") {
			@Override
			protected void onPressed() {
				Minecraft.getInstance().setScreen(new GuiResearchStationSelection(GuiResearchStation.this));
			}
		};
		addGuiElement(button);

		info = new Button(30, 8 + 12 + 4, 24, 12, "guistrings.research.info") {
			@Override
			protected void onPressed() {
				Inventory inv = getContainer().player.getInventory();
				Minecraft.getInstance().setScreen(new GuiResearchBook(
						new ContainerResearchBook(0, inv), inv, Component.empty()));
			}
		};
		addGuiElement(info);
		if (getContainer().researcherName == null) {
			info.setEnabled(false);
		}

		int x;
		int y;
		for (int i = 0; i < layoutSlots.length; i++) {
			x = (i % 3) * 18 + 98;
			y = (i / 3) * 18 + 98;
			layoutSlots[i] = new ItemSlot(x, y, ItemStack.EMPTY, this);
			addGuiElement(layoutSlots[i]);
		}
		addGuiElement(new Label(8, 8 + 18 * 2 + 12 + 1, "guistrings.research.progress"));
		addGuiElement(new Label(8 + 18, 8 + 3 * 18 + 10 + 4 + 10, "guistrings.research.input"));
		addGuiElement(new Label(8 + 5 * 18, 8 + 3 * 18 + 10 + 4 + 10, "guistrings.research.needed"));

		useAdjacentInventory = new Checkbox(8, 8 + 3 * 18 + 6, 16, 16, "guistrings.research.adj_inv") {
			@Override
			public void onToggled() {
				getContainer().toggleUseAdjacentInventory();
				setChecked(getContainer().useAdjacentInventory);
			}
		};
		Tooltip tip = new Tooltip(50, 20);
		tip.addTooltipElement(new Label(0, 0, "guistrings.research.use_adjacent_inventory"));
		useAdjacentInventory.setTooltip(tip);
		addGuiElement(useAdjacentInventory);

		invDir = new Button(80, 8 + 3 * 18 + 6, 40, 16, Direction.getDirectionFor(getContainer().tileEntity.inventoryDirection).getTranslationKey()) {
			@Override
			protected void onPressed() {
				getContainer().onDirPressed();
				refreshGui();
			}
		};
		tip = new Tooltip(50, 20);
		tip.addTooltipElement(new Label(0, 0, "guistrings.research.invDir"));
		invDir.setTooltip(tip);
		addGuiElement(invDir);

		invSide = new Button(120, 8 + 3 * 18 + 6, 40, 16, Direction.getDirectionFor(getContainer().tileEntity.inventorySide).getTranslationKey()) {
			@Override
			protected void onPressed() {
				getContainer().onSidePressed();
				refreshGui();
			}
		};
		tip = new Tooltip(50, 20);
		tip.addTooltipElement(new Label(0, 0, "guistrings.research.invSide"));
		invSide.setTooltip(tip);
		addGuiElement(invSide);
	}

	@Override
	public void setupElements() {
		String name = getContainer().researcherName == null ? "guistrings.research.no_researcher" : getContainer().researcherName;
		researcherLabel.setText(name);

		if (getContainer().researcherName == null) {
			cleanLayout();
			info.setEnabled(false);
		} else {
			info.setEnabled(true);
		}

		name = "guistrings.research.no_research";
		String researchName = getContainer().currentGoal;
		float progress = 0.f;
		if (researchName != null && !researchName.isEmpty()) {
			ResearchGoal g = ResearchRegistry.getResearch(researchName);
			if (g != null) {
				name = g.getUnlocalizedName();
				float total = g.getTotalResearchTime();
				float time = getContainer().progress;
				if (total == 0) {
					total = time;
				}
				progress = total == 0 ? 0 : time / total;
			}
			cleanLayout();
		} else {
			List<String> queue = getContainer().queuedResearch;
			if (!queue.isEmpty()) {
				String g1 = queue.get(0);
				ResearchGoal g = ResearchRegistry.getResearch(g1);
				if (g != null) {
					name = g.getUnlocalizedName();
					List<ItemStack> resources = g.getResourcesForDisplay();
					for (int i = 0; i < layoutSlots.length; i++) {
						if (i >= resources.size()) {
							layoutSlots[i].setItem(ItemStack.EMPTY);
						} else {
							ItemStack resource = resources.get(i);
							if (!ItemStack.isSameItemSameComponents(resource, layoutSlots[i].getStack())) {
								layoutSlots[i].setItem(resource.copy());
							}
						}
					}
				}
			} else {
				cleanLayout();
			}
		}
		bar.setProgress(progress);
		researchGoalLabel.setText(name);

		useAdjacentInventory.setChecked(getContainer().useAdjacentInventory);
		invDir.setText(Direction.getDirectionFor(getContainer().tileEntity.inventoryDirection).getTranslationKey());
		invSide.setText(Direction.getDirectionFor(getContainer().tileEntity.inventorySide).getTranslationKey());
	}

	private void cleanLayout() {
		for (ItemSlot layoutSlot : layoutSlots) {
			layoutSlot.setItem(ItemStack.EMPTY);
		}
	}
}
