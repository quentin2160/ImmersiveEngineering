/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.recipes;

import net.minecraft.resources.ResourceKey;
import blusunrize.immersiveengineering.mixin.accessors.ShapedRecipeAccess;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public record WrappingRecipeOutput<R extends Recipe<?>>(RecipeOutput wrapped,
														Function<R, Recipe<?>> transform) implements RecipeOutput
{
	public static WrappingRecipeOutput<ShapedRecipe> replaceShapedOutput(RecipeOutput out, ItemStack newResult)
	{
		return new WrappingRecipeOutput<>(out, recipe -> new ShapedRecipe(
				getField(recipe, "commonInfo"), getField(recipe, "bookInfo"),
				((ShapedRecipeAccess)recipe).getPattern(), net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(newResult)
		));
	}

	@Override
	public Builder advancement()
	{
		return wrapped.advancement();
	}

	@Override
	public void includeRootAdvancement()
	{
		wrapped.includeRootAdvancement();
	}

	@Override
	public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions)
	{
		wrapped.accept(id, transform.apply((R)recipe), advancement, conditions);
	}

	@SuppressWarnings("unchecked")
	private static <T> T getField(Object recipe, String name)
	{
		try
		{
			var field = net.minecraft.world.item.crafting.NormalCraftingRecipe.class.getDeclaredField(name);
			field.setAccessible(true);
			return (T)field.get(recipe);
		} catch(ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
	}
}
