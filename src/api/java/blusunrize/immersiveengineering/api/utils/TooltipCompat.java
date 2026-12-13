/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import net.minecraft.network.chat.Component;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Since 1.21.5 tooltips are built through a Consumer instead of a List. This list forwards everything added to it, so
 * IE's List based tooltip code can be reused.
 */
public final class TooltipCompat
{
	private TooltipCompat()
	{
	}

	public static List<Component> forward(Consumer<Component> adder)
	{
		return new AbstractList<>()
		{
			private final List<Component> added = new ArrayList<>();

			@Override
			public Component get(int index)
			{
				return added.get(index);
			}

			@Override
			public int size()
			{
				return added.size();
			}

			@Override
			public void add(int index, Component element)
			{
				added.add(index, element);
				adder.accept(element);
			}
		};
	}
}
