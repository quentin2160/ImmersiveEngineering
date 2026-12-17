/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import javax.annotation.Nullable;

public abstract class IERecipeCategory<T extends Recipe<?>> implements IRecipeCategory<RecipeHolder<T>>
{
	protected final IGuiHelper guiHelper;
	private final IRecipeHolderType<T> type;
	public MutableComponent title;
	private IDrawableStatic background;
	private IDrawable icon;

	public IERecipeCategory(IGuiHelper guiHelper, IRecipeHolderType<T> type, String localKey)
	{
		this.guiHelper = guiHelper;
		this.type = type;
		this.title = Component.translatable(localKey);
	}

	// 26.1 JEI: no background anymore, the size comes from it and it is drawn manually
	@Override
	public int getWidth()
	{
		return this.background.getWidth();
	}

	@Override
	public int getHeight()
	{
		return this.background.getHeight();
	}

	protected void setBackground(IDrawableStatic background)
	{
		this.background = background;
	}

	@Nullable
	@Override
	public IDrawable getIcon()
	{
		return this.icon;
	}

	protected void setIcon(ItemStack stack)
	{
		this.setIcon(this.guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, stack));
	}

	protected void setIcon(IDrawable icon)
	{
		this.icon = icon;
	}

	@Override
	public Component getTitle()
	{
		return this.title;
	}

	@Override
	public final IRecipeType<RecipeHolder<T>> getRecipeType()
	{
		return type;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> recipe, IFocusGroup focuses)
	{
		setRecipe(builder, recipe.value(), focuses);
	}

	public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses)
	{
	}

	@Override
	public void draw(RecipeHolder<T> recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY)
	{
		if(this.background!=null)
			this.background.draw(graphics);
		draw(recipe.value(), recipeSlotsView, graphics, mouseX, mouseY);
	}

	public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY)
	{
	}
}