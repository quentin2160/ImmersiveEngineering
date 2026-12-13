/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.crafting;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * 26.1: no longer extends ShapedRecipe (its serializer type is fixed); the base recipe still provides the shaped display
 */
public class NoContainersShapedRecipe<T extends ShapedRecipe> implements INoContainersRecipe
{
	private final T baseRecipe;

	public NoContainersShapedRecipe(T baseRecipe)
	{
		this.baseRecipe = baseRecipe;
	}

	public int getWidth()
	{
		return baseRecipe.getWidth();
	}

	public int getHeight()
	{
		return baseRecipe.getHeight();
	}

	@Override
	public T baseRecipe()
	{
		return baseRecipe;
	}
}
