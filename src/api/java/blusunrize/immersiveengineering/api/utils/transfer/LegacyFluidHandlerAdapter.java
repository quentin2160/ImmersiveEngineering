/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils.transfer;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

/**
 * Exposes one of IE's legacy {@link IFluidHandler}s as a {@link ResourceHandler}, for use as a capability.
 * Legacy fill/drain are not per-tank, so only index 0 performs transfers (the default bulk insert/extract iterate from
 * index 0 and thus behave like the legacy methods).
 */
@SuppressWarnings("removal")
public final class LegacyFluidHandlerAdapter implements ResourceHandler<FluidResource>
{
	private final IFluidHandler handler;
	private final DeferredOps ops = new DeferredOps();

	private LegacyFluidHandlerAdapter(IFluidHandler handler)
	{
		this.handler = handler;
	}

	@Nullable
	public static ResourceHandler<FluidResource> wrap(@Nullable IFluidHandler handler)
	{
		return handler==null?null: new LegacyFluidHandlerAdapter(handler);
	}

	@Override
	public int size()
	{
		return handler.getTanks();
	}

	@Override
	public FluidResource getResource(int index)
	{
		return FluidResource.of(handler.getFluidInTank(index));
	}

	@Override
	public long getAmountAsLong(int index)
	{
		return handler.getFluidInTank(index).getAmount();
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource)
	{
		return handler.getTankCapacity(index);
	}

	@Override
	public boolean isValid(int index, FluidResource resource)
	{
		return handler.isFluidValid(index, resource.toStack(1));
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
	{
		if(index!=0||resource.isEmpty()||amount <= 0)
			return 0;
		int filled = handler.fill(resource.toStack(amount), FluidAction.SIMULATE);
		if(filled > 0)
			ops.add(() -> handler.fill(resource.toStack(filled), FluidAction.EXECUTE), transaction);
		return filled;
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
	{
		if(index!=0||resource.isEmpty()||amount <= 0)
			return 0;
		FluidStack drained = handler.drain(resource.toStack(amount), FluidAction.SIMULATE);
		if(drained.isEmpty()||!resource.matches(drained))
			return 0;
		int count = drained.getAmount();
		ops.add(() -> handler.drain(resource.toStack(count), FluidAction.EXECUTE), transaction);
		return count;
	}
}
