/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils.transfer;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Keys pairing a 1.21.9+ transfer capability with IE's legacy handler type, plus conversions in both directions.
 * Used by IE's capability registrars and caches so that IE's (non-transactional) logic can stay unchanged.
 */
@SuppressWarnings("removal")
public final class LegacyCapabilities
{
	public static final Block<IItemHandler, ResourceHandler<ItemResource>> ITEM = new Block<>(
			Capabilities.Item.BLOCK, LegacyItemHandlerAdapter::wrap, h -> h==null?null: IItemHandler.of(h)
	);
	public static final Block<IFluidHandler, ResourceHandler<FluidResource>> FLUID = new Block<>(
			Capabilities.Fluid.BLOCK, LegacyFluidHandlerAdapter::wrap, h -> h==null?null: IFluidHandler.of(h)
	);
	public static final Block<IEnergyStorage, EnergyHandler> ENERGY = new Block<>(
			Capabilities.Energy.BLOCK, LegacyEnergyAdapter::wrap, h -> h==null?null: IEnergyStorage.of(h)
	);

	public static final Entity<IItemHandler, ResourceHandler<ItemResource>> ITEM_ENTITY = new Entity<>(
			Capabilities.Item.ENTITY_AUTOMATION, LegacyItemHandlerAdapter::wrap
	);
	public static final Entity<IFluidHandler, ResourceHandler<FluidResource>> FLUID_ENTITY = new Entity<>(
			Capabilities.Fluid.ENTITY, LegacyFluidHandlerAdapter::wrap
	);

	public static final Item<IItemHandler, ResourceHandler<ItemResource>> ITEM_ITEM = new Item<>(
			Capabilities.Item.ITEM, ItemAccessAdapters::items
	);
	public static final Item<IFluidHandlerItem, ResourceHandler<FluidResource>> FLUID_ITEM = new Item<>(
			Capabilities.Fluid.ITEM, ItemAccessAdapters::fluids
	);
	public static final Item<IEnergyStorage, EnergyHandler> ENERGY_ITEM = new Item<>(
			Capabilities.Energy.ITEM, ItemAccessAdapters::energy
	);

	private LegacyCapabilities()
	{
	}

	public record Block<L, N>(
			BlockCapability<N, Direction> capability, Function<L, N> toNew,
			Function<N, L> toLegacy
	)
	{
	}

	public record Entity<L, N>(EntityCapability<N, Direction> capability, Function<L, N> toNew)
	{
	}

	/**
	 * @param adapt creates a transactional view of a legacy handler created from a copy of the accessed stack
	 */
	public record Item<L, N>(
			ItemCapability<N, ItemAccess> capability, BiFunction<ItemAccess, Function<ItemStack, L>, N> adapt
	)
	{
	}
}
