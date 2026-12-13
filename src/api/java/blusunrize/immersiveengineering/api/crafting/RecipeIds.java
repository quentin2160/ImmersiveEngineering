/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/**
 * Helpers for the 1.21.2+ recipe API: recipe IDs are ResourceKeys and generic recipes no longer expose their result
 */
public final class RecipeIds
{
	private RecipeIds()
	{
	}

	public static ResourceKey<Recipe<?>> key(Identifier id)
	{
		return ResourceKey.create(Registries.RECIPE, id);
	}

	public static <R extends Recipe<?>> RecipeHolder<R> holder(Identifier id, R recipe)
	{
		return new RecipeHolder<>(key(id), recipe);
	}

	public static Identifier id(RecipeHolder<?> holder)
	{
		return holder.id().identifier();
	}

	public static ItemStack getResult(Recipe<?> recipe, HolderLookup.Provider registries)
	{
		if(recipe instanceof IESerializableRecipe ieRecipe)
			return ieRecipe.getResultItem(registries);
		ContextMap context = new ContextMap.Builder()
				.withParameter(SlotDisplayContext.REGISTRIES, registries)
				.create(SlotDisplayContext.CONTEXT);
		for(RecipeDisplay display : recipe.display())
		{
			ItemStack result = display.result().resolveForFirstStack(context);
			if(!result.isEmpty())
				return result;
		}
		return ItemStack.EMPTY;
	}
}
