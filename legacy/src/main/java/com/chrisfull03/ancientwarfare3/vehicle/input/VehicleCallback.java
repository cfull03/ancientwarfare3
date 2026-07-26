package com.chrisfull03.ancientwarfare3.vehicle.input;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.input.IInputCallback;
import com.chrisfull03.ancientwarfare3.vehicle.entity.VehicleBase;

import java.util.function.Consumer;

@SideOnly(Side.CLIENT)
public class VehicleCallback implements IInputCallback {
	private final Consumer<VehicleBase> callback;

	public VehicleCallback(Consumer<VehicleBase> callback) {
		this.callback = callback;
	}

	@Override
	public void onKeyPressed() {
		Minecraft mc = Minecraft.getMinecraft();
		VehicleBase vehicle = (VehicleBase) mc.player.getRidingEntity();
		callback.accept(vehicle);
	}
}
