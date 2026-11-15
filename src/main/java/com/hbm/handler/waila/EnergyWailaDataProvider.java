package com.hbm.handler.waila;

import java.util.List;
import java.util.Locale;

import com.hbm.main.MainRegistry;
import com.hbm.tileentity.network.TileEntityVoltageCable;

import api.hbm.energymk2.CableProperties;
import api.hbm.energymk2.IEnergyHandlerMK2;
import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.VoltageTier;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class EnergyWailaDataProvider implements IWailaDataProvider {

	private static final String THROUGHPUT_HE = "cableThroughputHEt";
	private static final String THROUGHPUT_AMPS = "cableThroughputAmps";
	private static final String THROUGHPUT_AVG_HE = "cableThroughputAvgHEt";
	private static final String THROUGHPUT_AVG_AMPS = "cableThroughputAvgAmps";

	private static final String POWER = "hbmPower";
	private static final String MAX_POWER = "hbmMaxPower";
	private static final String IN_VOLTAGE = "hbmInVoltage";
	private static final String IN_AMPS = "hbmInAmps";
	private static final String OUT_VOLTAGE = "hbmOutVoltage";
	private static final String OUT_AMPS = "hbmOutAmps";

	@Override
	public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
		return null;
	}

	@Override
	public List<String> getWailaHead(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
		return currenttip;
	}

	@Override
	public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
		final TileEntity tile = accessor.getTileEntity();
		try {
			if(tile instanceof TileEntityVoltageCable) {
				addCableBody((TileEntityVoltageCable) tile, currenttip, accessor.getNBTData());
			} else if(tile instanceof IEnergyHandlerMK2) {
				NBTTagCompound tag = accessor.getNBTData();
				if(tag == null || !tag.hasKey(MAX_POWER)) tag = writeEnergyData((IEnergyHandlerMK2) tile, new NBTTagCompound());
				addEnergyBody(currenttip, tag);
			}
		} catch(RuntimeException ex) {
			MainRegistry.logger.error("Could not build Waila body for " + tile, ex);
			throw ex;
		}
		return currenttip;
	}

	@Override
	public List<String> getWailaTail(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor, IWailaConfigHandler config) {
		return currenttip;
	}

	@Override
	public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y, int z) {
		try {
			if(tile instanceof TileEntityVoltageCable) {
				TileEntityVoltageCable cable = (TileEntityVoltageCable) tile;
				tag.setLong(THROUGHPUT_HE, cable.getLastEnergy());
				tag.setLong(THROUGHPUT_AMPS, cable.getLastAmperage());
				tag.setDouble(THROUGHPUT_AVG_HE, cable.getAvgEnergy());
				tag.setDouble(THROUGHPUT_AVG_AMPS, cable.getAvgAmperage());
			} else if(tile instanceof IEnergyHandlerMK2) {
				writeEnergyData((IEnergyHandlerMK2) tile, tag);
			}
		} catch(RuntimeException ex) {
			MainRegistry.logger.error("Could not write Waila NBT for " + tile, ex);
			throw ex;
		}
		return tag;
	}

	private static void addCableBody(TileEntityVoltageCable cable, List<String> tip, NBTTagCompound tag) {
		CableProperties props = cable.getCableProperties();
		tip.add(StatCollector.translateToLocalFormatted("hbm.waila.cable.maxVoltage", VoltageTier.format(props.voltage)));
		tip.add(StatCollector.translateToLocalFormatted("hbm.waila.cable.maxAmperage", formatNumber(props.maxAmperage)));
		tip.add(StatCollector.translateToLocalFormatted("hbm.waila.cable.loss", formatNumber(props.lossPerBlock)));

		if(tag == null || !tag.hasKey(THROUGHPUT_HE)) return;
		tip.add(StatCollector.translateToLocalFormatted("hbm.waila.cable.throughput", formatNumber(tag.getLong(THROUGHPUT_HE)), formatNumber(tag.getLong(THROUGHPUT_AMPS))));
		tip.add(StatCollector.translateToLocalFormatted("hbm.waila.cable.avg", formatNumber(tag.getDouble(THROUGHPUT_AVG_HE)), formatNumber(tag.getDouble(THROUGHPUT_AVG_AMPS))));
	}

	private static void addEnergyBody(List<String> tip, NBTTagCompound tag) {
		long maxPower = tag.getLong(MAX_POWER);
		if(maxPower > 0L) {
			tip.add(StatCollector.translateToLocalFormatted("hbm.waila.energy.stored", formatNumber(tag.getLong(POWER)), formatNumber(maxPower)));
		}
		if(tag.hasKey(IN_VOLTAGE)) {
			tip.add(StatCollector.translateToLocalFormatted("hbm.waila.energy.input", VoltageTier.format(tag.getLong(IN_VOLTAGE)), formatNumber(tag.getLong(IN_AMPS))));
		}
		if(tag.hasKey(OUT_VOLTAGE)) {
			tip.add(StatCollector.translateToLocalFormatted("hbm.waila.energy.output", VoltageTier.format(tag.getLong(OUT_VOLTAGE)), formatNumber(tag.getLong(OUT_AMPS))));
		}
	}

	private static NBTTagCompound writeEnergyData(IEnergyHandlerMK2 handler, NBTTagCompound tag) {
		tag.setLong(POWER, handler.getPower());
		tag.setLong(MAX_POWER, handler.getMaxPower());

		if(handler instanceof IEnergyReceiverMK2) {
			IEnergyReceiverMK2 receiver = (IEnergyReceiverMK2) handler;
			long voltage = receiver.getReceiverVoltage();
			if(VoltageTier.isConfigured(voltage)) {
				tag.setLong(IN_VOLTAGE, voltage);
				tag.setLong(IN_AMPS, receiver.getReceiverAmperage());
			}
		}
		if(handler instanceof IEnergyProviderMK2) {
			IEnergyProviderMK2 provider = (IEnergyProviderMK2) handler;
			long voltage = provider.getProviderVoltage();
			if(VoltageTier.isConfigured(voltage)) {
				tag.setLong(OUT_VOLTAGE, voltage);
				tag.setLong(OUT_AMPS, provider.getProviderAmperage());
			}
		}
		return tag;
	}

	private static String formatNumber(long value) {
		return String.format(Locale.US, "%,d", value);
	}

	private static String formatNumber(double value) {
		return String.format(Locale.US, "%,.1f", value);
	}
}
