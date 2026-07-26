package com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.json;

import net.minecraft.nbt.NBTTagCompound;
import com.chrisfull03.ancientwarfare3.structure.api.TemplateRule;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplate;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.FixResult;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.RuleDataFixerBase;

public class JsonSimplificationFixer extends RuleDataFixerBase {
	@Override
	public StructureTemplate.Version getVersion() {
		return new StructureTemplate.Version(2, 3);
	}

	@Override
	public boolean isForRule(String ruleName) {
		return true; //so many rules that use JSON so just check it for every single one
	}

	@Override
	protected FixResult<String> fixData(String ruleName, String data) {
		if (!Json.isSerializedJSON(data)) {
			return new FixResult.NotModified<>(data);
		}

		NBTTagCompound tag = JsonTagReader.parseTagCompound(data);

		return new FixResult.Modified<>(TemplateRule.JSON_PREFIX + tag.toString(), "JsonSimplificationFixer");
	}
}
