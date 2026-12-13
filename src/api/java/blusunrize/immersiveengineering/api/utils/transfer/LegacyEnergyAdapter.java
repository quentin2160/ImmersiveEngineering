/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils.transfer;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

/**
 * Exposes one of IE's legacy {@link IEnergyStorage}s as an {@link EnergyHandler}, for use as a capability
 */
@SuppressWarnings("removal")
public final class LegacyEnergyAdapter implements EnergyHandler
{
	private final IEnergyStorage storage;
	private final DeferredOps ops = new DeferredOps();

	private LegacyEnergyAdapter(IEnergyStorage storage)
	{
		this.storage = storage;
	}

	@Nullable
	public static EnergyHandler wrap(@Nullable IEnergyStorage storage)
	{
		return storage==null?null: new LegacyEnergyAdapter(storage);
	}

	@Override
	public long getAmountAsLong()
	{
		return storage.getEnergyStored();
	}

	@Override
	public long getCapacityAsLong()
	{
		return storage.getMaxEnergyStored();
	}

	@Override
	public int insert(int amount, TransactionContext transaction)
	{
		if(amount <= 0||!storage.canReceive())
			return 0;
		int received = storage.receiveEnergy(amount, true);
		if(received > 0)
			ops.add(() -> storage.receiveEnergy(received, false), transaction);
		return received;
	}

	@Override
	public int extract(int amount, TransactionContext transaction)
	{
		if(amount <= 0||!storage.canExtract())
			return 0;
		int extracted = storage.extractEnergy(amount, true);
		if(extracted > 0)
			ops.add(() -> storage.extractEnergy(extracted, false), transaction);
		return extracted;
	}
}
