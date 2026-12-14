/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * 26.1: several item hooks now take {@link ItemInstance} and return {@link ItemStackTemplate}
 */
public final class ItemInstanceCompat
{
	private ItemInstanceCompat()
	{
	}

	public static ItemStack toStack(ItemInstance instance)
	{
		if(instance instanceof ItemStack stack)
			return stack;
		if(instance instanceof ItemStackTemplate template)
			return template.create();
		throw new IllegalArgumentException("Unknown item instance: "+instance);
	}

	@Nullable
	public static ItemStackTemplate toTemplate(ItemStack stack)
	{
		return stack.isEmpty()?null: ItemStackTemplate.fromNonEmptyStack(stack);
	}
}
