package com.hbm.items.gt;

import java.util.List;

import com.hbm.lib.RefStrings;
import com.hbm.main.MainRegistry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/** One stage of the GT-style ore chain. The meta picks the ore or element, a null key means that meta doesn't exist. */
public class ItemGtMaterial extends Item {

	private final String stage;
	private final String[] keys;
	@SideOnly(Side.CLIENT) private IIcon[] icons;
	private Item washedInto;

	public ItemGtMaterial(String stage, String[] keys) {
		this.stage = stage;
		this.keys = keys;
		this.setHasSubtypes(true);
		this.setUnlocalizedName("gt_" + stage);
		this.setCreativeTab(MainRegistry.partsTab);
	}

	/** Crushed ore only: what a cauldron turns it into. Washes the whole stack for one level of water, like GregTech. */
	public void setWashedInto(Item washed) {
		this.washedInto = washed;
	}

	private ItemStack washed(ItemStack stack) {
		return new ItemStack(washedInto, stack.stackSize, stack.getItemDamage());
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if(washedInto != null && world.getBlock(x, y, z) == Blocks.cauldron) {
			int level = world.getBlockMetadata(x, y, z);
			if(level > 0) {
				if(!world.isRemote) {
					world.setBlockMetadataWithNotify(x, y, z, level - 1, 3);
					player.inventory.setInventorySlotContents(player.inventory.currentItem, washed(stack));
				}
				return true;
			}
		}
		return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
	}

	@Override
	public boolean onEntityItemUpdate(EntityItem entity) {
		World world = entity.worldObj;
		if(washedInto != null && !world.isRemote) {
			int x = MathHelper.floor_double(entity.posX);
			int y = MathHelper.floor_double(entity.posY);
			int z = MathHelper.floor_double(entity.posZ);
			int level = world.getBlock(x, y, z) == Blocks.cauldron ? world.getBlockMetadata(x, y, z) : 0;
			if(level > 0) {
				entity.setEntityItemStack(washed(entity.getEntityItem()));
				entity.delayBeforeCanPickup = 0;
				entity.motionX = 0;
				entity.motionY = 0;
				entity.motionZ = 0;
				entity.posX = x + 0.5;
				entity.posY = y + 1.5;
				entity.posZ = z + 0.5;
				world.setBlockMetadataWithNotify(x, y, z, level - 1, 3);
				return true;
			}
		}
		return super.onEntityItemUpdate(entity);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		if(washedInto != null) list.add(StatCollector.translateToLocal("gt.tooltip.cauldron"));
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		int meta = stack.getItemDamage();
		String key = meta >= 0 && meta < keys.length ? keys[meta] : null;
		if(key == null) return super.getItemStackDisplayName(stack);
		return StatCollector.translateToLocalFormatted("item.gt_stage." + stage, StatCollector.translateToLocal("gt.material." + key));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubItems(Item item, CreativeTabs tab, List list) {
		for(int i = 0; i < keys.length; i++) {
			if(keys[i] != null) list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		icons = new IIcon[keys.length];
		for(int i = 0; i < keys.length; i++) {
			if(keys[i] != null) icons[i] = reg.registerIcon(RefStrings.MODID + ":gtmat/" + stage + "_" + keys[i]);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int meta) {
		return meta >= 0 && meta < icons.length && icons[meta] != null ? icons[meta] : icons[firstKey()];
	}

	private int firstKey() {
		for(int i = 0; i < keys.length; i++) {
			if(keys[i] != null) return i;
		}
		return 0;
	}
}
