/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.crafting;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import javax.annotation.Nullable;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public abstract class IESerializableRecipe implements Recipe<RecipeInput>
{
	protected final TagOutput outputDummy;
	protected final RecipeType<?> type;

	protected <T extends Recipe<?>>
	IESerializableRecipe(TagOutput outputDummy, IERecipeTypes.TypeWithClass<T> type)
	{
		this.outputDummy = outputDummy;
		this.type = type.get();
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	public ItemStack getToastSymbol()
	{
		return getIESerializer().getIcon();
	}

	@Override
	public boolean matches(RecipeInput inv, Level worldIn)
	{
		return false;
	}

	@Override
	public final ItemStack assemble(RecipeInput inv)
	{
		return assemble(inv, null);
	}

	public ItemStack assemble(RecipeInput inv, @Nullable Provider access)
	{
		return this.outputDummy.get();
	}

	public ItemStack getResultItem(@Nullable Provider access)
	{
		return this.outputDummy.get();
	}

	public boolean canCraftInDimensions(int width, int height)
	{
		return false;
	}

	@Override
	public boolean showNotification()
	{
		return false;
	}

	@Override
	public String group()
	{
		return "";
	}

	@Override
	public PlacementInfo placementInfo()
	{
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory()
	{
		return RecipeBookCategories.CRAFTING_MISC;
	}

	@Override
	@SuppressWarnings("unchecked")
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer()
	{
		return (RecipeSerializer<? extends Recipe<RecipeInput>>)(RecipeSerializer<?>)getIESerializer().vanilla();
	}

	protected abstract IERecipeSerializer<?> getIESerializer();

	@Override
	@SuppressWarnings("unchecked")
	public RecipeType<? extends Recipe<RecipeInput>> getType()
	{
		return (RecipeType<? extends Recipe<RecipeInput>>)this.type;
	}
}
