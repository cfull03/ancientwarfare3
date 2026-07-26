package com.chrisfull03.ancientwarfare3.automation.proxy;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.common.Loader;
import com.chrisfull03.ancientwarfare3.automation.AncientWarfareAutomation;
import com.chrisfull03.ancientwarfare3.core.interfaces.ITorque.ITorqueTile;

public class RFProxy {
	//TODO  look into simplifying this implementation / I don't think this proxy stuff is even needed.
	public static RFProxy instance;

	public static void loadInstance() {
		if (Loader.isModLoaded("redstoneflux")) {
			try {
				instance = (RFProxy) Class.forName("com.chrisfull03.ancientwarfare3.automation.proxy.RFProxyActual").newInstance();
				AncientWarfareAutomation.LOG.info("RF Compatability loaded successfully");
			}
			catch (Exception e) {
				e.printStackTrace();
				instance = new RFProxy();
			}
		} else {
			instance = new RFProxy();
		}
	}

	protected RFProxy() {
		//NOOP
	}

	public boolean isRFTile(TileEntity te) {
		return false;
	}

	public double transferPower(ITorqueTile generator, EnumFacing from, TileEntity target) {
		return 0;
	}

}
