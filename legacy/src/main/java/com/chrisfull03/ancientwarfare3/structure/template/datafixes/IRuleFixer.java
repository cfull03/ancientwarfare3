package com.chrisfull03.ancientwarfare3.structure.template.datafixes;

import net.minecraft.util.Tuple;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplate;

import java.util.List;

public interface IRuleFixer {
	StructureTemplate.Version getVersion();

	boolean isForRule(String ruleName);

	FixResult<Tuple<String, List<String>>> fix(String ruleName, List<String> data);
}
