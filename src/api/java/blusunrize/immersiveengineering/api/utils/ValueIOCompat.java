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

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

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

	// Bridges for objects that moved to ValueIOSerializable (FluidTank, ItemStackHandler, EnergyStorage, ...)

	public static CompoundTag save(ValueIOSerializable object, HolderLookup.Provider provider)
	{
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
		object.serialize(output);
		return output.buildResult();
	}

	public static CompoundTag saveInto(ValueIOSerializable object, HolderLookup.Provider provider, CompoundTag target)
	{
		target.merge(save(object, provider));
		return target;
	}

	public static void load(ValueIOSerializable object, HolderLookup.Provider provider, Tag tag)
	{
		CompoundTag compound = tag instanceof CompoundTag c?c: new CompoundTag();
		object.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, provider, compound));
	}

	public static <T extends ValueIOSerializable> T loadAndReturn(T object, HolderLookup.Provider provider, Tag tag)
	{
		load(object, provider, tag);
		return object;
	}

	public static void loadAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider provider)
	{
		ContainerHelper.loadAllItems(TagValueInput.create(ProblemReporter.DISCARDING, provider, tag), items);
	}

	public static CompoundTag saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider provider)
	{
		return saveAllItems(tag, items, true, provider);
	}

	public static CompoundTag saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, boolean alsoWhenEmpty, HolderLookup.Provider provider)
	{
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
		ContainerHelper.saveAllItems(output, items, alsoWhenEmpty);
		tag.merge(output.buildResult());
		return tag;
	}
}
