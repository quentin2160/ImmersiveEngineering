/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils.transfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * Item capabilities in 1.21.9+ only see a copy of the stack; changes have to be committed through
 * {@link ItemAccess#exchange}. These adapters run the legacy (component based) handler on a fresh copy and exchange
 * the modified copy back, which makes them transactional.
 */
@SuppressWarnings("removal")
final class ItemAccessAdapters
{
	private ItemAccessAdapters()
	{
	}

	private static ItemStack current(ItemAccess access)
	{
		return access.getResource().toStack(Math.max(1, access.getAmount()));
	}

	private static <L> int modify(
			ItemAccess access, Function<ItemStack, L> factory, ToIntFunction<L> op, TransactionContext transaction
	)
	{
		ItemStack copy = current(access);
		L handler = factory.apply(copy);
		if(handler==null)
			return 0;
		int moved = op.applyAsInt(handler);
		if(moved <= 0)
			return 0;
		ItemStack result = handler instanceof IFluidHandlerItem fluidItem?fluidItem.getContainer(): copy;
		int count = access.getAmount();
		if(access.exchange(ItemResource.of(result), count, transaction)!=count)
			return 0;
		return moved;
	}

	@Nullable
	static EnergyHandler energy(ItemAccess access, Function<ItemStack, IEnergyStorage> factory)
	{
		if(factory.apply(current(access))==null)
			return null;
		return new EnergyHandler()
		{
			@Override
			public long getAmountAsLong()
			{
				IEnergyStorage s = factory.apply(current(access));
				return s==null?0: s.getEnergyStored();
			}

			@Override
			public long getCapacityAsLong()
			{
				IEnergyStorage s = factory.apply(current(access));
				return s==null?0: s.getMaxEnergyStored();
			}

			@Override
			public int insert(int amount, TransactionContext transaction)
			{
				return modify(access, factory, s -> s.receiveEnergy(amount, false), transaction);
			}

			@Override
			public int extract(int amount, TransactionContext transaction)
			{
				return modify(access, factory, s -> s.extractEnergy(amount, false), transaction);
			}
		};
	}

	@Nullable
	static ResourceHandler<FluidResource> fluids(ItemAccess access, Function<ItemStack, IFluidHandlerItem> factory)
	{
		IFluidHandlerItem probe = factory.apply(current(access));
		if(probe==null)
			return null;
		return new ResourceHandler<>()
		{
			private IFluidHandlerItem view()
			{
				return factory.apply(current(access));
			}

			@Override
			public int size()
			{
				return view().getTanks();
			}

			@Override
			public FluidResource getResource(int index)
			{
				return FluidResource.of(view().getFluidInTank(index));
			}

			@Override
			public long getAmountAsLong(int index)
			{
				return view().getFluidInTank(index).getAmount();
			}

			@Override
			public long getCapacityAsLong(int index, FluidResource resource)
			{
				return view().getTankCapacity(index);
			}

			@Override
			public boolean isValid(int index, FluidResource resource)
			{
				return view().isFluidValid(index, resource.toStack(1));
			}

			@Override
			public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
			{
				if(index!=0||resource.isEmpty()||amount <= 0)
					return 0;
				return modify(access, factory, h -> h.fill(resource.toStack(amount), FluidAction.EXECUTE), transaction);
			}

			@Override
			public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
			{
				if(index!=0||resource.isEmpty()||amount <= 0)
					return 0;
				return modify(access, factory, h -> {
					FluidStack drained = h.drain(resource.toStack(amount), FluidAction.EXECUTE);
					return resource.matches(drained)?drained.getAmount(): 0;
				}, transaction);
			}
		};
	}

	@Nullable
	static ResourceHandler<ItemResource> items(ItemAccess access, Function<ItemStack, IItemHandler> factory)
	{
		if(factory.apply(current(access))==null)
			return null;
		return new ResourceHandler<>()
		{
			private IItemHandler view()
			{
				return factory.apply(current(access));
			}

			@Override
			public int size()
			{
				return view().getSlots();
			}

			@Override
			public ItemResource getResource(int index)
			{
				return ItemResource.of(view().getStackInSlot(index));
			}

			@Override
			public long getAmountAsLong(int index)
			{
				return view().getStackInSlot(index).getCount();
			}

			@Override
			public long getCapacityAsLong(int index, ItemResource resource)
			{
				return view().getSlotLimit(index);
			}

			@Override
			public boolean isValid(int index, ItemResource resource)
			{
				return view().isItemValid(index, resource.toStack());
			}

			@Override
			public int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
			{
				if(resource.isEmpty()||amount <= 0)
					return 0;
				return modify(access, factory, h -> amount-h.insertItem(index, resource.toStack(amount), false).getCount(), transaction);
			}

			@Override
			public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
			{
				if(resource.isEmpty()||amount <= 0)
					return 0;
				return modify(access, factory, h -> {
					if(!resource.matches(h.getStackInSlot(index)))
						return 0;
					return h.extractItem(index, amount, false).getCount();
				}, transaction);
			}
		};
	}
}
