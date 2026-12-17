/*
 * BluSunrize
 * Copyright (c) 2022
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.crafting;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.List;
import blusunrize.immersiveengineering.api.utils.ValueIOCompat;
import net.minecraft.core.HolderLookup;
import blusunrize.immersiveengineering.api.crafting.TagOutput;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import javax.annotation.Nonnull;

public class LazyShapelessRecipe extends ShapelessRecipe
{
	private final TagOutput result;
	private final RecipeSerializer<LazyShapelessRecipe> serializer;

	public LazyShapelessRecipe(
			String groups, TagOutput result, List<Ingredient> ingredients, RecipeSerializer<LazyShapelessRecipe> serializer
	)
	{
		// The real result is resolved lazily from a tag; vanilla needs a template, so use a placeholder
		super(new CommonInfo(true), new CraftingBookInfo(CraftingBookCategory.MISC, groups), new ItemStackTemplate(Items.BARRIER), ingredients);
		this.result = result;
		this.serializer = serializer;
	}

	@Nonnull
	
	public ItemStack getResultItem(Provider access)
	{
		return result.get();
	}

	@Nonnull
	@Override
	public ItemStack assemble(CraftingInput p_44260_)
	{
		HolderLookup.Provider access = ValueIOCompat.registries(null);
		return result.get().copy();
	}

	@Nonnull
	@Override
	@SuppressWarnings("unchecked")
	public RecipeSerializer<ShapelessRecipe> getSerializer()
	{
		return (RecipeSerializer<ShapelessRecipe>)(RecipeSerializer<?>)serializer;
	}

	public List<Ingredient> getIngredientList()
	{
		return ((blusunrize.immersiveengineering.mixin.accessors.ShapelessRecipeAccess)this).getIngredients();
	}

	public TagOutput getResult()
	{
		return result;
	}
}
