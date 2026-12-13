/*
 * BluSunrize
 * Copyright (c) 2022
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.lib.manual.utils;

import blusunrize.lib.manual.ManualUtils;
import blusunrize.lib.manual.PositionedItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

import java.util.Objects;
import java.util.function.Consumer;

public class ManualRecipeRef
{
	private final ItemStack output;
	private final PositionedItemStack[] layout;
	private final Identifier recipeName;

	public ManualRecipeRef(ItemStack output)
	{
		this.output = Objects.requireNonNull(output);
		this.layout = null;
		this.recipeName = null;
	}

	public ManualRecipeRef(PositionedItemStack[] layout)
	{
		this.output = null;
		this.layout = Objects.requireNonNull(layout);
		this.recipeName = null;
	}

	public ManualRecipeRef(Identifier recipeName)
	{
		this.output = null;
		this.layout = null;
		this.recipeName = Objects.requireNonNull(recipeName);
	}

	public boolean isLayout()
	{
		return layout!=null;
	}

	public PositionedItemStack[] getLayout()
	{
		return Objects.requireNonNull(layout);
	}

	public boolean isResult()
	{
		return output!=null;
	}

	public ItemStack getResult()
	{
		return Objects.requireNonNull(output);
	}

	public boolean isRecipeName()
	{
		return recipeName!=null;
	}

	public Identifier getRecipeName()
	{
		return Objects.requireNonNull(recipeName);
	}

	public <C extends RecipeInput, R extends Recipe<C>>
	void forEachMatchingRecipe(RecipeType<R> type, Consumer<R> out)
	{
		RecipeMap recipeMap = ClientRecipeCache.get();
		if(isRecipeName())
		{
			RecipeHolder<?> holder = recipeMap.byKey(ResourceKey.create(Registries.RECIPE, getRecipeName()));
			if(holder!=null&&holder.value().getType()==type)
				out.accept((R)holder.value());
		}
		else
			for(RecipeHolder<R> recipe : recipeMap.byType(type))
				if(ManualUtils.stackMatchesObject(ClientRecipeCache.getResult(recipe.value()), getResult()))
					out.accept(recipe.value());
	}
}
