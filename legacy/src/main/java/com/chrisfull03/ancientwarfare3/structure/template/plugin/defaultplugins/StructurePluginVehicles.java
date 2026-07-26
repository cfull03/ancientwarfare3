package com.chrisfull03.ancientwarfare3.structure.template.plugin.defaultplugins;

import com.chrisfull03.ancientwarfare3.structure.api.StructureContentPlugin;
import com.chrisfull03.ancientwarfare3.structure.template.StructurePluginManager;
import com.chrisfull03.ancientwarfare3.structure.template.plugin.defaultplugins.entityrules.TemplateRuleVehicle;
import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

public class StructurePluginVehicles implements StructureContentPlugin {
	@Override
	public void addHandledBlocks(StructurePluginManager manager) {
		//noop
	}

	@Override
	public void addHandledEntities(StructurePluginManager manager) {
		manager.registerEntityHandler(TemplateRuleVehicle.PLUGIN_NAME, VehicleBase.class, TemplateRuleVehicle::new, TemplateRuleVehicle::new);
	}
}
