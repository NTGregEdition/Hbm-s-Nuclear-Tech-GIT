package com.hbm.blocks.network;

import java.util.List;

import api.hbm.block.IToolable;
import api.hbm.block.IToolable.ToolType;
import api.hbm.energymk2.CableProperties;
import api.hbm.energymk2.VoltageTier;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.lib.RefStrings;
import com.hbm.tileentity.network.TileEntityVoltageCable;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockVoltageCableBox extends PowerCableBox implements ITooltipProvider, IToolable {

	public static final int[] SIZES = { 16, 8, 4, 2, 1 };

	private final String tier;
	private final CableProperties[] properties = new CableProperties[SIZES.length];

	public BlockVoltageCableBox(Material material, String tier, long voltage, long baseAmperage, long lossPerBlock) {
		super(material);
		this.tier = tier;
		for(int i = 0; i < SIZES.length; i++) {
			properties[i] = new CableProperties(tier + "_box_" + SIZES[i] + "x", voltage, baseAmperage * SIZES[i], lossPerBlock);
		}
	}

	public CableProperties getProperties(int meta) {
		return properties[Math.abs(meta % properties.length)];
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityVoltageCable();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister) {
		super.registerBlockIcons(iconRegister);
		for(int i = 0; i < iconEnd.length; i++) iconEnd[i] = iconRegister.registerIcon(RefStrings.MODID + ":boxduct_cable_" + tier + "_end_" + i);
	}

	@Override
	public boolean canConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir, TileEntity tile) {
		return tile instanceof TileEntityVoltageCable && ((TileEntityVoltageCable) tile).isConnected(dir);
	}

	@Override
	public int getSubCount() {
		return SIZES.length;
	}

	@Override
	public String getOverrideDisplayName(ItemStack stack) {
		String name = StatCollector.translateToLocal(getUnlocalizedName() + ".name");
		return StatCollector.translateToLocalFormatted("hbm.voltage.cableSize", name, SIZES[rectify(stack.getItemDamage())]);
	}

	@Override
	public boolean isFlammable(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileEntityVoltageCable && ((TileEntityVoltageCable) tile).isElectricalBurnQueued();
	}

	@Override
	public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
		return isFlammable(world, x, y, z, face) ? 60 : 0;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block changedBlock) {
		super.onNeighborBlockChange(world, x, y, z, changedBlock);
		if(world.isRemote) return;
		TileEntity tile = world.getTileEntity(x, y, z);
		if(tile instanceof TileEntityVoltageCable) {
			((TileEntityVoltageCable) tile).clearCutsForChangedNeighbours();
		}
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float hitX, float hitY, float hitZ, ToolType tool) {
		if(tool != ToolType.WIRE_CUTTER) return false;
		if(world.isRemote) return true;

		TileEntity tile = world.getTileEntity(x, y, z);
		if(!(tile instanceof TileEntityVoltageCable)) return false;
		return ((TileEntityVoltageCable) tile).toggleConnection(ForgeDirection.getOrientation(side));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		CableProperties props = getProperties(stack.getItemDamage());
		list.add(EnumChatFormatting.AQUA + StatCollector.translateToLocal("hbm.voltage.generic") + ": " + VoltageTier.format(props.voltage));
		list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocalFormatted("hbm.voltage.amperageLimit", props.maxAmperage, props.maxEnergyPerTick));
		list.add(EnumChatFormatting.RED + StatCollector.translateToLocalFormatted("hbm.voltage.loss", props.lossPerBlock));
		list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("hbm.voltage.wireCutterHint"));
	}
}
