/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

/**
 * Since 1.21.2 item and block properties must know their registry ID before the item/block is constructed. IE builds
 * its properties inside the constructors, so the ID being registered is made available here while the registry
 * supplier runs.
 */
public final class RegistryIds
{
	private static final ThreadLocal<Identifier> CURRENT = new ThreadLocal<>();

	private RegistryIds()
	{
	}

	public static <T> Supplier<T> withId(Identifier id, Supplier<T> make)
	{
		return () -> {
			Identifier previous = CURRENT.get();
			CURRENT.set(id);
			try
			{
				return make.get();
			} finally
			{
				if(previous==null)
					CURRENT.remove();
				else
					CURRENT.set(previous);
			}
		};
	}

	public static Item.Properties itemProperties()
	{
		return applyItemId(RegistryIds.itemProperties());
	}

	public static Item.Properties applyItemId(Item.Properties properties)
	{
		Identifier id = CURRENT.get();
		if(id!=null)
			properties.setId(ResourceKey.create(Registries.ITEM, id));
		return properties;
	}

	public static BlockBehaviour.Properties applyBlockId(BlockBehaviour.Properties properties)
	{
		Identifier id = CURRENT.get();
		if(id!=null)
			properties.setId(ResourceKey.create(Registries.BLOCK, id));
		return properties;
	}
}
