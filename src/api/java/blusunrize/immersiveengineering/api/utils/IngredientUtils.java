/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.crafting.DifferenceIngredient;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import java.util.Arrays;
import java.util.stream.Stream;

public class IngredientUtils
{
	public static boolean stacksMatchIngredientList(List<Ingredient> list, NonNullList<ItemStack> stacks)
	{
		return stacksMatchList(list, stacks, i -> 1, Ingredient::test);
	}

	public static boolean stacksMatchIngredientWithSizeList(List<IngredientWithSize> list, NonNullList<ItemStack> stacks)
	{
		return stacksMatchList(list, stacks, IngredientWithSize::getCount, IngredientWithSize::testIgnoringSize);
	}

	public static Ingredient createIngredientFromList(List<ItemStack> list)
	{
		return Ingredient.of(list.stream().map(ItemStack::getItem));
	}

	/**
	 * Replacement for the removed Ingredient.of(TagKey). Unknown tags (e.g. in datagen) give an unbound named set
	 */
	public static Ingredient of(TagKey<Item> tag)
	{
		return Ingredient.of(BuiltInRegistries.ITEM.get(tag)
				.<net.minecraft.core.HolderSet<Item>>map(h -> h)
				.orElseGet(() -> net.minecraft.core.HolderSet.emptyNamed(BuiltInRegistries.ITEM, tag)));
	}

	public static net.neoforged.neoforge.fluids.crafting.FluidIngredient fluidTag(TagKey<net.minecraft.world.level.material.Fluid> tag)
	{
		return net.neoforged.neoforge.fluids.crafting.FluidIngredient.of(BuiltInRegistries.FLUID.get(tag)
				.<net.minecraft.core.HolderSet<net.minecraft.world.level.material.Fluid>>map(h -> h)
				.orElseGet(() -> net.minecraft.core.HolderSet.emptyNamed(BuiltInRegistries.FLUID, tag)));
	}

	/**
	 * 26.1: vanilla ingredients can't be empty, this one matches nothing (and reports isEmpty)
	 */
	public static Ingredient empty()
	{
		Ingredient barrier = Ingredient.of(Items.BARRIER);
		return DifferenceIngredient.of(barrier, barrier);
	}

	/**
	 * Replacement for the removed Ingredient.of(ItemStack): respects components if the stack has any
	 */
	public static Ingredient of(ItemStack stack)
	{
		if(stack.isEmpty())
			return empty();
		if(stack.getComponentsPatch().isEmpty())
			return Ingredient.of(stack.getItem());
		return DataComponentIngredient.of(false, stack);
	}

	public static Ingredient of(ItemStack... stacks)
	{
		if(stacks.length==1)
			return of(stacks[0]);
		return Ingredient.of(Arrays.stream(stacks).map(ItemStack::getItem));
	}

	public static Stream<ItemStack> getStacks(Ingredient ingredient)
	{
		return ingredient.items().map(ItemStack::new);
	}

	private static <T> boolean stacksMatchList(List<T> list, NonNullList<ItemStack> stacks, Function<T, Integer> size,
											   BiPredicate<T, ItemStack> matchesIgnoringSize)
	{
		List<ItemStack> queryList = new ArrayList<>(stacks.size());
		for(ItemStack s : stacks)
			if(!s.isEmpty())
				queryList.add(s.copy());

		for(T ingr : list)
			if(ingr!=null)
			{
				int amount = size.apply(ingr);
				Iterator<ItemStack> it = queryList.iterator();
				while(it.hasNext())
				{
					ItemStack query = it.next();
					if(!query.isEmpty())
					{
						if(matchesIgnoringSize.test(ingr, query))
						{
							if(query.getCount() > amount)
							{
								query.shrink(amount);
								amount = 0;
							}
							else
							{
								amount -= query.getCount();
								query.setCount(0);
							}
						}
						if(query.getCount() <= 0)
							it.remove();
						if(amount <= 0)
							break;
					}
				}
				if(amount > 0)
					return false;
			}
		return true;
	}

	public static boolean hasPlayerIngredient(Player player, IngredientWithSize ingredient)
	{
		int amount = ingredient.getCount();
		ItemStack itemstack;
		for(InteractionHand hand : InteractionHand.values())
		{
			itemstack = player.getItemInHand(hand);
			if(ingredient.test(itemstack))
			{
				amount -= itemstack.getCount();
				if(amount <= 0)
					return true;
			}
		}
		for(int i = 0; i < player.getInventory().getContainerSize(); i++)
		{
			itemstack = player.getInventory().getItem(i);
			if(ingredient.test(itemstack))
			{
				amount -= itemstack.getCount();
				if(amount <= 0)
					return true;
			}
		}
		return amount <= 0;
	}

	public static void consumePlayerIngredient(Player player, IngredientWithSize ingredient)
	{
		int amount = ingredient.getCount();
		ItemStack itemstack;
		for(InteractionHand hand : InteractionHand.values())
		{
			itemstack = player.getItemInHand(hand);
			if(ingredient.testIgnoringSize(itemstack))
			{
				int taken = Math.min(amount, itemstack.getCount());
				amount -= taken;
				itemstack.shrink(taken);
				if(itemstack.getCount() <= 0)
					player.setItemInHand(hand, ItemStack.EMPTY);
				if(amount <= 0)
					return;
			}
		}
		for(int i = 0; i < player.getInventory().getContainerSize(); i++)
		{
			itemstack = player.getInventory().getItem(i);
			if(ingredient.testIgnoringSize(itemstack))
			{
				int taken = Math.min(amount, itemstack.getCount());
				amount -= taken;
				itemstack.shrink(taken);
				if(itemstack.getCount() <= 0)
					player.getInventory().setItem(i, ItemStack.EMPTY);
				if(amount <= 0)
					return;
			}
		}
	}
}
