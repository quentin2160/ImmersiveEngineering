/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.crafting;

import blusunrize.immersiveengineering.common.util.RecipeSerializers;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.List;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

public interface INoContainersRecipe extends CraftingRecipe
{
	CraftingRecipe baseRecipe();

	@Override
	default boolean matches(@Nonnull CraftingInput pContainer, @Nonnull Level pLevel)
	{
		return baseRecipe().matches(pContainer, pLevel);
	}

	@Nonnull
	@Override
	default ItemStack assemble(@Nonnull CraftingInput pContainer)
	{
		return baseRecipe().assemble(pContainer);
	}

	@Nonnull
	@Override
	default RecipeSerializer<? extends CraftingRecipe> getSerializer()
	{
		return RecipeSerializers.NO_CONTAINER_SERIALIZER.get();
	}

	@Nonnull
	@Override
	default NonNullList<ItemStack> getRemainingItems(@Nonnull CraftingInput pContainer)
	{
		return NonNullList.withSize(pContainer.size(), ItemStack.EMPTY);
	}

	@Override
	default boolean isSpecial()
	{
		return baseRecipe().isSpecial();
	}

	@Override
	default boolean showNotification()
	{
		return baseRecipe().showNotification();
	}

	@Nonnull
	@Override
	default String group()
	{
		return baseRecipe().group();
	}

	@Override
	default PlacementInfo placementInfo()
	{
		return baseRecipe().placementInfo();
	}

	@Override
	default List<RecipeDisplay> display()
	{
		return baseRecipe().display();
	}

	@Override
	default CraftingBookCategory category()
	{
		return baseRecipe().category();
	}
}
