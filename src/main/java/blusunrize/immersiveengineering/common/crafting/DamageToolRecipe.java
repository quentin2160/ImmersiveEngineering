/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.crafting;

import net.minecraft.world.item.ItemStackTemplate;
import java.util.ArrayList;
import blusunrize.immersiveengineering.common.util.RecipeSerializers;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class DamageToolRecipe extends ShapelessRecipe
{
	private final List<Ingredient> ingredients;
	private final ItemStack result;

	public DamageToolRecipe(String group, ItemStack result, Ingredient tool, List<Ingredient> input)
	{
		this(group, result, addTo(tool, input));
	}

	private DamageToolRecipe(String group, ItemStack result, List<Ingredient> allIngredients)
	{
		super(new CommonInfo(true), new CraftingBookInfo(CraftingBookCategory.MISC, group), ItemStackTemplate.fromNonEmptyStack(result), allIngredients);
		this.ingredients = allIngredients;
		this.result = result;
	}

	private static List<Ingredient> addTo(Ingredient additional, List<Ingredient> old)
	{
		List<Ingredient> result = new ArrayList<>(old);
		result.add(additional);
		return result;
	}

	public List<Ingredient> getIngredients()
	{
		return ingredients;
	}

	public ItemStack getResult()
	{
		return result;
	}

	@Nonnull
	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput inv)
	{
		NonNullList<ItemStack> remains = super.getRemainingItems(inv);
		for(int i = 0; i < remains.size(); i++)
		{
			ItemStack s = inv.getItem(i);
			ItemStack remain = remains.get(i);
			ItemStack tool = ItemStack.EMPTY;
			int toolDamageSlot = getIngredients().size()-1;
			if(remain.isEmpty()&&!s.isEmpty()&&getIngredients().get(toolDamageSlot).test(s))
				tool = s.copy();
			else if(!remain.isEmpty()&&getIngredients().get(toolDamageSlot).test(remain))
				tool = remain;
			if(!tool.isEmpty()&&tool.isDamageableItem())
			{
				tool.setDamageValue(tool.getDamageValue()+1);
				if(tool.getDamageValue() > tool.getMaxDamage())
					tool = ItemStack.EMPTY;
				remains.set(i, tool);
			}
		}
		return remains;
	}

	@Override
	public boolean matches(CraftingInput matrix, Level world)
	{
		List<Ingredient> required = new LinkedList<>(getIngredients());

		for(int i = 0; i < matrix.size(); i++)
		{
			ItemStack slot = matrix.getItem(i);
			if(!slot.isEmpty())
			{
				boolean inRecipe = false;
				Iterator<Ingredient> iterator = required.iterator();
				while(iterator.hasNext())
				{
					Ingredient next = iterator.next();
					if(next.test(slot))
					{
						inRecipe = true;
						iterator.remove();
						break;
					}
				}
				if(!inRecipe)
					return false;
			}
		}
		return required.isEmpty();
	}

	@Nonnull
	@Override
	@SuppressWarnings("unchecked")
	public RecipeSerializer<ShapelessRecipe> getSerializer()
	{
		return (RecipeSerializer<ShapelessRecipe>)(RecipeSerializer<?>)RecipeSerializers.DAMAGE_TOOL_SERIALIZER.get();
	}

	public Ingredient getTool()
	{
		return getIngredients().get(getIngredients().size()-1);
	}
}