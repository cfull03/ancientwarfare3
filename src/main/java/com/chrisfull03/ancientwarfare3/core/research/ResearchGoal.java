package com.chrisfull03.ancientwarfare3.core.research;

import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;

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

	public Set<ResearchGoal> getDependencies() {
		return dependencies.stream().map(ResearchRegistry::getResearch).collect(Collectors.toSet());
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
