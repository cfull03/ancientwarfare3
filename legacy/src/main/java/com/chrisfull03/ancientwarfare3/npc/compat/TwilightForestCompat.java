package com.chrisfull03.ancientwarfare3.npc.compat;

import net.minecraftforge.fml.relauncher.ReflectionHelper;
import com.chrisfull03.ancientwarfare3.core.compat.ICompat;
import com.chrisfull03.ancientwarfare3.core.util.WorldTools;
import com.chrisfull03.ancientwarfare3.npc.AncientWarfareNPC;

import java.lang.reflect.Field;

public class TwilightForestCompat implements ICompat {
	@Override
	public String getModId() {
		return "twilightforest";
	}

	@Override
	public void init() {
		int dimensionId;
		try {
			Field dimensionField = ReflectionHelper.findField(Class.forName("twilightforest.TFConfig"), "dimension");
			Field dimensionIdField = ReflectionHelper.findField(Class.forName("twilightforest.TFConfig$Dimension"), "dimensionID");
			dimensionId = dimensionIdField.getInt(dimensionField.get(null));
		}
		catch (ClassNotFoundException | IllegalAccessException | IllegalArgumentException e) {
			AncientWarfareNPC.LOG.error("Error initiating Twilight Forest compatibility: ", e);
			return;
		}
		WorldTools.registerDimensionDaytimeLogic(dimensionId, world -> world.getWorldTime() % 24000 < 12000);
	}
}
