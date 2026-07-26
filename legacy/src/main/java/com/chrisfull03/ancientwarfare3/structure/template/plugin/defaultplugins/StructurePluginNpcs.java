package com.chrisfull03.ancientwarfare3.structure.template.plugin.defaultplugins;

import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.init.AWNPCBlocks;
import com.chrisfull03.ancientwarfare3.structure.api.StructureContentPlugin;
import com.chrisfull03.ancientwarfare3.structure.template.StructurePluginManager;
import com.chrisfull03.ancientwarfare3.structure.template.plugin.defaultplugins.blockrules.TemplateRuleBlockTile;
import com.chrisfull03.ancientwarfare3.structure.template.plugin.defaultplugins.entityrules.TemplateRuleEntityNpc;

public class StructurePluginNpcs implements StructureContentPlugin {
	@Override
	public void addHandledBlocks(StructurePluginManager manager) {
		manager.registerBlockHandler(TemplateRuleBlockTile.PLUGIN_NAME, AWNPCBlocks.TOWN_HALL, TemplateRuleBlockTile::new, TemplateRuleBlockTile::new);
	}

	@Override
	public void addHandledEntities(StructurePluginManager manager) {
		manager.<NpcBase>registerEntityHandler(TemplateRuleEntityNpc.PLUGIN_NAME, NpcBase.class::isAssignableFrom, TemplateRuleEntityNpc::new, TemplateRuleEntityNpc::new);
	}
}
