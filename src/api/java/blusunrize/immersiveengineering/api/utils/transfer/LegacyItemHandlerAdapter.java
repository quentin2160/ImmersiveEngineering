/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils.transfer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

/**
 * Exposes one of IE's legacy {@link IItemHandler}s as a {@link ResourceHandler}, for use as a capability
 */
@SuppressWarnings("removal")
public final class LegacyItemHandlerAdapter implements ResourceHandler<ItemResource>
{
	private final IItemHandler handler;
	private final DeferredOps ops = new DeferredOps();

	private LegacyItemHandlerAdapter(IItemHandler handler)
	{
		this.handler = handler;
	}

	@Nullable
	public static ResourceHandler<ItemResource> wrap(@Nullable IItemHandler handler)
	{
		return handler==null?null: new LegacyItemHandlerAdapter(handler);
	}

	@Override
	public int size()
	{
		return handler.getSlots();
	}

	@Override
	public ItemResource getResource(int index)
	{
		return ItemResource.of(handler.getStackInSlot(index));
	}

	@Override
	public long getAmountAsLong(int index)
	{
		return handler.getStackInSlot(index).getCount();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource)
	{
		int limit = handler.getSlotLimit(index);
		return resource.isEmpty()?limit: Math.min(limit, resource.getMaxStackSize());
	}

	@Override
	public boolean isValid(int index, ItemResource resource)
	{
		return handler.isItemValid(index, resource.toStack());
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
	{
		if(resource.isEmpty()||amount <= 0)
			return 0;
		ItemStack remainder = handler.insertItem(index, resource.toStack(amount), true);
		int inserted = amount-remainder.getCount();
		if(inserted > 0)
			ops.add(() -> handler.insertItem(index, resource.toStack(inserted), false), transaction);
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
	{
		if(resource.isEmpty()||amount <= 0||!resource.matches(handler.getStackInSlot(index)))
			return 0;
		ItemStack extracted = handler.extractItem(index, amount, true);
		if(!resource.matches(extracted))
			return 0;
		int count = extracted.getCount();
		if(count > 0)
			ops.add(() -> handler.extractItem(index, count, false), transaction);
		return count;
	}
}
