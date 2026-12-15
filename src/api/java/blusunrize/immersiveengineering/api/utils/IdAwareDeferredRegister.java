/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

/**
 * Items and blocks need their ID in their properties since 1.21.2. This register makes the ID of the entry being
 * created available to {@link RegistryIds#itemProperties()} and {@link RegistryIds#applyBlockId}.
 */
public class IdAwareDeferredRegister<T> extends DeferredRegister<T>
{
	public IdAwareDeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace)
	{
		super(registryKey, namespace);
	}

	@Override
	public <I extends T> DeferredHolder<T, I> register(String name, Function<Identifier, ? extends I> func)
	{
		return super.register(name, key -> RegistryIds.withId(key, () -> func.apply(key)).get());
	}
}
