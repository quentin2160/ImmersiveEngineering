/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils.transfer;

import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Queues operations on a legacy (non-transactional) handler and only executes them when the root transaction commits.
 * Simulated results are used to compute the transferred amounts.
 */
final class DeferredOps extends SnapshotJournal<Integer>
{
	private final List<Runnable> pending = new ArrayList<>();

	void add(Runnable op, TransactionContext transaction)
	{
		updateSnapshots(transaction);
		pending.add(op);
	}

	@Override
	protected Integer createSnapshot()
	{
		return pending.size();
	}

	@Override
	protected void revertToSnapshot(Integer snapshot)
	{
		while(pending.size() > snapshot)
			pending.removeLast();
	}

	@Override
	protected void onRootCommit(Integer originalState)
	{
		List<Runnable> toRun = new ArrayList<>(pending);
		pending.clear();
		toRun.forEach(Runnable::run);
	}
}
