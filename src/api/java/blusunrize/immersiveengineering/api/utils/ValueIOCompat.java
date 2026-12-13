/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;

/**
 * Bridges the 1.21.6+ ValueInput/ValueOutput serialization to the CompoundTag based code used throughout IE
 */
public final class ValueIOCompat
{
	@SuppressWarnings("deprecation")
	private static final MapCodec<CompoundTag> WHOLE_TAG = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

	private ValueIOCompat()
	{
	}

	public static CompoundTag readAll(ValueInput input)
	{
		return input.read(WHOLE_TAG).orElseGet(CompoundTag::new);
	}

	public static void writeAll(ValueOutput output, CompoundTag tag)
	{
		if(!tag.isEmpty())
			output.store(WHOLE_TAG, tag);
	}

	public static HolderLookup.Provider registries(@Nullable Level level)
	{
		if(level!=null)
			return level.registryAccess();
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if(server!=null)
			return server.registryAccess();
		return RegistryAccess.EMPTY;
	}
}
