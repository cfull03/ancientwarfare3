package com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers;

import com.chrisfull03.ancientwarfare3.npc.datafixes.FactionExpansionEntityFixer;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplate.Version;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.FixResult;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.json.Json;
import com.chrisfull03.ancientwarfare3.structure.template.datafixes.fixers.json.Json.JsonObject;

import java.util.Optional;

public class FactionExpansionFixer extends RuleDataFixerBase {
	private static final Version VERSION = new Version(2, 2);

	@SuppressWarnings("ConstantConditions")
	@Override
	protected FixResult<String> fixData(String ruleName, String data) {
		Optional<JsonObject> parsedJson = Json.parseJson(data);

		if (!parsedJson.isPresent()) {
			return new FixResult.NotModified<>(data);
		}

		JsonObject json = parsedJson.get();
		JsonObject entityData = json.getObject("val").getObject("entityData");
		if (entityData.getObject("val").getObject("factionName") != null) {
			Json.JsonValue factionName = entityData.getObject("val").getObject("factionName").getValue("val");
			factionName.setStringValue(FactionExpansionEntityFixer.RENAMES.getOrDefault(factionName.getStringValue(), factionName.getStringValue()));
		}

		return new FixResult.Modified<>(Json.getJsonData(json), "FactionExpansionFixer");
	}

	@Override
	public Version getVersion() {
		return VERSION;
	}

	@Override
	public boolean isForRule(String ruleName) {
		return ruleName.equals("AWNpc");
	}
}
