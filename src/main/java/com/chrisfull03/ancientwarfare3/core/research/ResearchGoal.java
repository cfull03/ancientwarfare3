package com.chrisfull03.ancientwarfare3.core.research;

import com.chrisfull03.ancientwarfare3.core.config.AWCoreConfig;
import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ResearchGoal {
	private final String researchName;
	private final Set<String> dependencies;
	private final List<ResearchResource> researchResources;
	private final int researchTime;
	private Set<String> resolvedFullDependencies;

	public ResearchGoal(String name, Set<String> dependencies, List<ResearchResource> researchResources, int researchTime) {
		this.researchName = name;
		this.dependencies = dependencies;
		this.researchResources = researchResources;
		this.researchTime = researchTime;
	}

	/**
	 * Attempt to consume research resources from an inventory. Returns true if research may start.
	 */
	public boolean tryStart(IItemHandler handler) {
		if (!AWCoreConfig.ENABLE_RESEARCH_RESOURCE_USE.get()) {
			return true;
		}
		if (researchResources.isEmpty()) {
			return true;
		}
		List<ResearchResource> required = new ArrayList<>(researchResources);
		for (ResearchResource resource : required) {
			if (countMatching(handler, resource) < resource.count()) {
				return false;
			}
		}
		for (ResearchResource resource : required) {
			extractMatching(handler, resource);
		}
		return true;
	}

	private static int countMatching(IItemHandler handler, ResearchResource resource) {
		int total = 0;
		for (int i = 0; i < handler.getSlots(); i++) {
			ItemStack slot = handler.getStackInSlot(i);
			if (resource.matches(slot)) {
				total += slot.getCount();
				if (total >= resource.count()) {
					return total;
				}
			}
		}
		return total;
	}

	private static void extractMatching(IItemHandler handler, ResearchResource resource) {
		int remaining = resource.count();
		for (int i = 0; i < handler.getSlots() && remaining > 0; i++) {
			ItemStack slot = handler.getStackInSlot(i);
			if (!resource.matches(slot)) {
				continue;
			}
			ItemStack extracted = handler.extractItem(i, remaining, false);
			remaining -= extracted.getCount();
		}
	}

	public int getTotalResearchTime() {
		return researchTime;
	}

	public String getName() {
		return researchName;
	}

	public String getUnlocalizedName() {
		return getUnlocalizedName(researchName);
	}

	public static String getUnlocalizedName(String researchName) {
		return "research." + researchName;
	}

	public List<ResearchResource> getResearchResources() {
		return researchResources;
	}

	public List<ItemStack> getResourcesForDisplay() {
		List<ItemStack> stacks = new ArrayList<>();
		for (ResearchResource resource : researchResources) {
			ItemStack display = resource.displayStack();
			if (!display.isEmpty()) {
				stacks.add(display);
			}
		}
		return stacks;
	}

	public Set<ResearchGoal> getDependencies() {
		return dependencies.stream()
				.map(ResearchRegistry::getResearch)
				.filter(java.util.Objects::nonNull)
				.collect(Collectors.toSet());
	}

	boolean canResearch(Set<String> knownResearch) {
		return knownResearch.containsAll(resolveFullDependenciesFor(this));
	}

	private static Set<String> resolveFullDependenciesFor(ResearchGoal goal) {
		if (goal.resolvedFullDependencies != null) {
			return goal.resolvedFullDependencies;
		}
		Set<String> foundDependencies = new HashSet<>();
		LinkedList<String> openList = new LinkedList<>(goal.dependencies);
		while (!openList.isEmpty()) {
			String dep = openList.poll();
			foundDependencies.add(dep);
			ResearchGoal g1 = ResearchRegistry.getResearch(dep);
			if (g1 == null) {
				continue;
			}
			for (String goalName : g1.dependencies) {
				if (!foundDependencies.contains(goalName)) {
					foundDependencies.add(goalName);
					openList.add(goalName);
				}
			}
		}
		goal.resolvedFullDependencies = foundDependencies;
		return foundDependencies;
	}

	@Override
	public boolean equals(Object o) {
		return this == o || o instanceof ResearchGoal other && researchName.equals(other.researchName);
	}

	@Override
	public int hashCode() {
		return researchName.hashCode();
	}
}
