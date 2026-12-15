/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.crafting.fluidaware;

import net.minecraft.world.level.Level;
import java.util.List;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStackTemplate;
import blusunrize.immersiveengineering.common.crafting.fluidaware.AbstractFluidAwareRecipe.IMatchLocation;
import blusunrize.immersiveengineering.common.util.RecipeSerializers;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import blusunrize.immersiveengineering.mixin.accessors.ShapedRecipeAccess;
import net.minecraft.world.item.crafting.*;

import javax.annotation.Nonnull;

// TODO to follow Neo convention this needs to have ShapedRecipe as the superclass instead AFAR
public abstract class AbstractShapedRecipe<MatchLocation extends IMatchLocation>
		extends ShapedRecipe implements IFluidAwareRecipe<MatchLocation>
{
	private final ItemStackTemplate result;

	public AbstractShapedRecipe(ShapedRecipe vanilla)
	{
		super(
				new CommonInfo(vanilla.showNotification()),
				new CraftingBookInfo(vanilla.category(), vanilla.group()),
				vanilla.pattern,
				((ShapedRecipeAccess)vanilla).getResult()
		);
		this.result = ((ShapedRecipeAccess)vanilla).getResult();
	}

	public boolean canCraftInDimensions(int width, int height)
	{
		return width >= this.getWidth()&&height >= this.getHeight();
	}

	@Nonnull
	@Override
	@SuppressWarnings("unchecked")
	public RecipeSerializer<ShapedRecipe> getSerializer()
	{
		// The IE serializer handles the subclass; generic types of RecipeSerializer are erased at runtime
		return (RecipeSerializer<ShapedRecipe>)(RecipeSerializer<?>)RecipeSerializers.IE_SHAPED_SERIALIZER.get();
	}

	public ShapedRecipe toVanilla()
	{
		return new ShapedRecipe(
				new CommonInfo(showNotification()), new CraftingBookInfo(category(), group()), pattern,
				result
		);
	}

	@Override
	public List<Ingredient> getIngredientList()
	{
		return getIngredients().stream().map(o -> o.orElse(null)).toList();
	}

	@Override
	public ItemStack getResultStack()
	{
		return result.create();
	}

	@Nonnull
	@Override
	public ItemStack assemble(@Nonnull CraftingInput inv)
	{
		return IFluidAwareRecipe.super.assemble(inv);
	}

	@Nonnull
	@Override
	public NonNullList<ItemStack> getRemainingItems(@Nonnull CraftingInput inv)
	{
		return IFluidAwareRecipe.super.getRemainingItems(inv);
	}

	@Override
	public boolean matches(@Nonnull CraftingInput inv, @Nonnull Level level)
	{
		return IFluidAwareRecipe.super.matches(inv, level);
	}
}
