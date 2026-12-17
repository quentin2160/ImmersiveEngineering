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
		// 26.1: recipes can't be rebuilt from their getters anymore, so swap the result in the serialized form
		return new WrappingRecipeOutput<>(out, recipe -> {
			var json = Recipe.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, recipe).getOrThrow().getAsJsonObject();
			json.add("result", net.minecraft.world.item.ItemStackTemplate.CODEC.encodeStart(
					com.mojang.serialization.JsonOps.INSTANCE, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(newResult)
			).getOrThrow());
			return Recipe.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json).getOrThrow();
		});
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
}
