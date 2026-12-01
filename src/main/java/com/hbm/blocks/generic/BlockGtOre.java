package com.hbm.blocks.generic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.dim.SolarSystem.Body;
import com.hbm.items.gt.GtMaterials;
import com.hbm.lib.RefStrings;
import com.hbm.main.MainRegistry;
import com.hbm.render.block.RenderBlockMultipass;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * GT-style ore: meta selects the host rock drawn behind the ore overlay. The slot order is shared with the
 * HostRocks table in NTGECore, which picks the meta when it places the ore.
 */
public class BlockGtOre extends Block implements IBlockMultiPass, IBlockMulti {

	/** 0 stone, 1-5 granite/diorite/andesite/limestone/marble, 6 basalt, 7 netherrack, 8 end stone, 9-15 planet rocks */
	private static final String[] HOST_TEXTURES = {
		"stone",
		RefStrings.MODID + ":gtore/host_granite", RefStrings.MODID + ":gtore/host_diorite", RefStrings.MODID + ":gtore/host_andesite",
		RefStrings.MODID + ":gtore/host_limestone", RefStrings.MODID + ":gtore/host_marble",
		null,
		"netherrack", "end_stone",
		null, null, null, null, null, null, null
	};
	/** Slots without a fixed texture take the stone texture of the matching body, like BlockOre does */
	private static final Body[] HOST_BODIES = {
		null, null, null, null, null, null,
		Body.TEKTO, null, null,
		Body.MUN, Body.DUNA, Body.IKE, Body.EVE, Body.DRES, Body.MOHO, Body.MINMUS
	};

	private final String key;
	private final boolean small;
	private final int multiplier;
	private final Supplier<Block> drop;
	private final Supplier<Item> dropItem;
	@SideOnly(Side.CLIENT) private IIcon[] hostIcons;

	/** @param drop what a small ore drops; @param dropItem an item dropped instead of the block itself, like coal. Both may be null. */
	public BlockGtOre(String key, boolean small, int harvestLevel, Supplier<Block> drop, Supplier<Item> dropItem, int multiplier) {
		super(Material.rock);
		this.key = key;
		this.small = small;
		this.multiplier = multiplier;
		this.drop = drop;
		this.dropItem = dropItem;
		String name = (small ? "ore_gt_small_" : "ore_gt_") + key;
		this.setBlockName(name);
		this.setBlockTextureName(RefStrings.MODID + ":gtore/" + (small ? "small_" : "") + key);
		this.setCreativeTab(MainRegistry.blockTab);
		this.setHardness(3.0F);
		this.setResistance(5.0F);
		this.setHarvestLevel("pickaxe", harvestLevel);
	}

	@Override
	public int getSubCount() {
		return HOST_TEXTURES.length;
	}

	@Override
	public Item getItemDropped(int meta, java.util.Random rand, int fortune) {
		if(dropItem != null) return dropItem.get();
		Block dropped = small && drop != null ? drop.get() : null;
		return Item.getItemFromBlock(dropped != null ? dropped : this);
	}

	/** Same rules as GregTech: big ores drop raw ore, more with fortune; small ores drop crushed ore. Silk touch keeps the block. */
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		Random random = world.rand;
		ItemStack drop = null;
		if(small) {
			int amount = Math.max(1, multiplier + (fortune > 0 ? random.nextInt(1 + fortune * multiplier) : 0) / 2);
			drop = GtMaterials.crushed(key, amount);
		} else if(dropItem == null) {
			int added = fortune > 0 ? Math.max(0, random.nextInt(Math.min(fortune, 3) + 2) - 1) : 0;
			drop = GtMaterials.raw(key, 1 + added);
		}
		if(drop == null) drop = new ItemStack(getItemDropped(meta, random, fortune), quantityDroppedWithBonus(fortune, random), damageDropped(meta));

		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		drops.add(drop);
		return drops;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public String getOverrideDisplayName(ItemStack stack) {
		String ore = StatCollector.translateToLocal(getUnlocalizedName() + ".name");
		return StatCollector.translateToLocalFormatted("tile.ore_gt.host." + rectify(stack.getItemDamage()), ore);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		for(int i = 0; i < getSubCount(); i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	public int getPasses() {
		return 2;
	}

	@Override
	public boolean shouldRenderItemMulti() {
		return true;
	}

	@Override
	public int getRenderType() {
		return IBlockMultiPass.getRenderType();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		hostIcons = new IIcon[HOST_TEXTURES.length];
		for(int i = 0; i < hostIcons.length; i++) {
			String texture = HOST_TEXTURES[i];
			if(HOST_BODIES[i] != null) texture = HOST_BODIES[i].getStoneTexture().toString().replaceAll("textures/blocks/", "").replaceAll("\\.png", "");
			hostIcons[i] = reg.registerIcon(texture);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		return getIcon(side, world.getBlockMetadata(x, y, z));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return RenderBlockMultipass.currentPass == 0 ? hostIcons[rectify(meta)] : blockIcon;
	}
}
