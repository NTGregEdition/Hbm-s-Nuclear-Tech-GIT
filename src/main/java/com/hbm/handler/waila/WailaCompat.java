package com.hbm.handler.waila;

import com.hbm.tileentity.network.TileEntityVoltageCable;

import api.hbm.energymk2.IEnergyHandlerMK2;
import cpw.mods.fml.common.event.FMLInterModComms;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

public class WailaCompat {

	public static void callbackRegister(IWailaRegistrar register) {
		final IWailaDataProvider energyProvider = new EnergyWailaDataProvider();

		register.registerBodyProvider(energyProvider, TileEntityVoltageCable.class);
		register.registerBodyProvider(energyProvider, IEnergyHandlerMK2.class);

		register.registerNBTProvider(energyProvider, TileEntityVoltageCable.class);
		register.registerNBTProvider(energyProvider, IEnergyHandlerMK2.class);
	}

	public static void init() {
		FMLInterModComms.sendMessage("Waila", "register", WailaCompat.class.getName() + ".callbackRegister");
	}
}
