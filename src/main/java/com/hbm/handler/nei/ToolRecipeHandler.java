package com.hbm.handler.nei;

import com.hbm.items.tool.ItemCraftingDegradation;
import com.hbm.items.tool.ToolMat;

import codechicken.nei.recipe.ShapedRecipeHandler;
import net.minecraft.item.ItemStack;

public class ToolRecipeHandler extends ShapedRecipeHandler {

	public String getHandlerId() {
		return ShapedRecipeHandler.class.getName();
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if(!ItemCraftingDegradation.isListed(result)) return;
		for(ToolMat mat : ToolMat.ALL) super.loadCraftingRecipes(new ItemStack(result.getItem(), 1, mat.id));
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if("item".equals(inputId) && ingredients.length > 0 && ingredients[0] instanceof ItemStack) ingredients[0] = ItemCraftingDegradation.toListed((ItemStack) ingredients[0]);
	}
}
