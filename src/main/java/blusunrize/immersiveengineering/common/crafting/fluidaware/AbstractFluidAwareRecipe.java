/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.crafting.fluidaware;

import java.util.List;
import net.minecraft.world.item.crafting.PlacementInfo;
import blusunrize.immersiveengineering.common.crafting.fluidaware.AbstractFluidAwareRecipe.IMatchLocation;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nonnull;

public abstract class AbstractFluidAwareRecipe<MatchLocation extends IMatchLocation> implements IFluidAwareRecipe<MatchLocation>
{
	protected final static boolean[] BOOLEANS = {true, false};

	private final List<Ingredient> recipeItems;
	private final ItemStackTemplate recipeOutput;
	private final String group;

	public AbstractFluidAwareRecipe(
			String groupIn, List<Ingredient> recipeItemsIn, ItemStackTemplate recipeOutputIn
	)
	{
		this.group = groupIn;
		this.recipeItems = recipeItemsIn;
		this.recipeOutput = recipeOutputIn;
	}

	@Nonnull
	@Override
	public String group()
	{
		return this.group;
	}

	@Override
	public boolean showNotification()
	{
		return true;
	}

	@Override
	public PlacementInfo placementInfo()
	{
		return PlacementInfo.create(this.recipeItems);
	}

	@Nonnull
	@Override
	public ItemStack getResultStack()
	{
		return this.recipeOutput.create();
	}

	public ItemStackTemplate getResultTemplate()
	{
		return this.recipeOutput;
	}

	@Nonnull
	@Override
	public List<Ingredient> getIngredientList()
	{
		return this.recipeItems;
	}

	@Override
	public CraftingBookCategory category()
	{
		return CraftingBookCategory.MISC;
	}

	public interface IMatchLocation
	{
		int getListIndex(int x, int y);
	}
}
