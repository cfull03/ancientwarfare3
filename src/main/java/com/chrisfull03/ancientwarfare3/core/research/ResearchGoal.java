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
		List<ItemStack> toExtract = new ArrayList<>();
		for (ResearchResource resource : researchResources) {
			ItemStack match = findMatch(handler, resource);
			if (match.isEmpty()) {
				return false;
			}
			toExtract.add(match);
		}
		for (ItemStack stack : toExtract) {
			extractExact(handler, stack);
		}
		return true;
	}

	private static ItemStack findMatch(IItemHandler handler, ResearchResource resource) {
		int needed = resource.count();
		ItemStack found = ItemStack.EMPTY;
		for (int i = 0; i < handler.getSlots(); i++) {
			ItemStack slot = handler.getStackInSlot(i);
			if (slot.isEmpty() || !resource.matches(slot)) {
				continue;
			}
			ItemStack extracted = handler.extractItem(i, needed, true);
			if (extracted.getCount() >= needed) {
				found = extracted.copy();
				found.setCount(needed);
				return found;
			}
		}
		// multi-slot accumulate
		int remaining = needed;
		for (int i = 0; i < handler.getSlots() && remaining > 0; i++) {
			ItemStack slot = handler.getStackInSlot(i);
			if (slot.isEmpty() || !resource.matches(slot)) {
				continue;
			}
			ItemStack sim = handler.extractItem(i, remaining, true);
			remaining -= sim.getCount();
			if (found.isEmpty()) {
				found = sim.copy();
			} else {
				found.grow(sim.getCount());
			}
		}
		return remaining <= 0 ? found : ItemStack.EMPTY;
	}

	private static void extractExact(IItemHandler handler, ItemStack needed) {
		int remaining = needed.getCount();
		for (int i = 0; i < handler.getSlots() && remaining > 0; i++) {
			ItemStack slot = handler.getStackInSlot(i);
			if (slot.isEmpty() || slot.getItem() != needed.getItem()) {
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
			if (resource.item().isPresent()) {
				stacks.add(new ItemStack(resource.item().get(), Math.max(1, resource.count())));
			} else if (resource.tag().isPresent()) {
				var tag = resource.tag().get();
				var opt = net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(tag);
				opt.flatMap(holders -> holders.stream().findFirst()).ifPresent(holder ->
						stacks.add(new ItemStack(holder.value(), Math.max(1, resource.count()))));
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
