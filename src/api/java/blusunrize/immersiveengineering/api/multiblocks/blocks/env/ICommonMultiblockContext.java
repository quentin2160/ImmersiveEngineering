/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.multiblocks.blocks.env;

import blusunrize.immersiveengineering.api.utils.transfer.LegacyCapabilities;

import blusunrize.immersiveengineering.api.multiblocks.blocks.util.MultiblockFace;
import blusunrize.immersiveengineering.api.multiblocks.blocks.util.RelativeBlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

import java.util.function.Supplier;

@NonExtendable

public interface ICommonMultiblockContext
{
	default <T> Supplier<T> getCapabilityAt(BlockCapability<T, Direction> capability, MultiblockFace face)
	{
		return getCapabilityAt(capability, face.posInMultiblock(), face.face());
	}

	<T> Supplier<T> getCapabilityAt(
			BlockCapability<T, Direction> capability, BlockPos posRelativeToMB, RelativeBlockFace face
	);

	default <T> Supplier<T> getVoidCapabilityAt(
			BlockCapability<T, Void> capability, BlockPos posRelativeToMB
	)
	{
		return getCapabilityAt(capability, posRelativeToMB, null);
	}

	<T, C> Supplier<T> getCapabilityAt(
			BlockCapability<T, C> capability, BlockPos posRelativeToMB, C context
	);

	// Legacy (IItemHandler etc.) views of the 1.21.9+ transfer capabilities

	default <L, N> Supplier<L> getCapabilityAt(LegacyCapabilities.Block<L, N> capability, MultiblockFace face)
	{
		Supplier<N> inner = getCapabilityAt(capability.capability(), face);
		return () -> capability.toLegacy().apply(inner.get());
	}

	default <L, N> Supplier<L> getCapabilityAt(
			LegacyCapabilities.Block<L, N> capability, BlockPos posRelativeToMB, RelativeBlockFace face
	)
	{
		Supplier<N> inner = getCapabilityAt(capability.capability(), posRelativeToMB, face);
		return () -> capability.toLegacy().apply(inner.get());
	}
}
