package com.hbm.handler.nei;

import com.hbm.items.gt.GtMaterials;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

public class GtCauldronHandler extends NEIUniversalHandler {

	public GtCauldronHandler() {
		super("Cauldron Washing", new ItemStack(Items.cauldron), GtMaterials.washingRecipes());
	}

	@Override
	public String getKey() {
		return "ntmGtCauldron";
	}

	@Override
	public String getRecipeName() {
		return StatCollector.translateToLocal("nei.gtCauldron");
	}
}
