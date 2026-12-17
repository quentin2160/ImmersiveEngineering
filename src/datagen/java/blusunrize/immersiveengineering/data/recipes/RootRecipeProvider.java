/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.recipes;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.concurrent.CompletableFuture;

// RecipeProvider overrides name to "Recipes" with a final override, so we cannot have more than two "top-level"
// providers inheriting from it
public class RootRecipeProvider extends RecipeProvider.Runner
{
	public RootRecipeProvider(PackOutput packOutput, CompletableFuture<Provider> registries)
	{
		super(packOutput, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(Provider registries, RecipeOutput out)
	{
		return new RecipeProvider(registries, out)
		{
			@Override
			protected void buildRecipes()
			{
				new OreRecipes(registries, out).buildRecipes(out);
				new ToolRecipes(registries, out).buildRecipes(out);
				new DecorationRecipes(registries, out).buildRecipes(out);
				new IngredientRecipes(registries, out).buildRecipes(out);
				new DeviceRecipes(registries, out).buildRecipes(out);
				new MultiblockRecipes(registries, out).buildRecipes(out);
				new MiscRecipes(registries, out).buildRecipes(out);
				new ClocheRecipes(registries, out).buildRecipes(out);
			}
		};
	}

	@Override
	public String getName()
	{
		return "Immersive Engineering recipes";
	}
}
