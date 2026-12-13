/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Optional;

/**
 * Replacements for the ItemStack/FluidStack NBT helpers removed in 1.21.2+
 */
public final class NbtCompat
{
	private NbtCompat()
	{
	}

	private static <T> Tag encode(Codec<T> codec, T value, HolderLookup.Provider provider)
	{
		return codec.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), value).getOrThrow();
	}

	private static <T> Optional<T> decode(Codec<T> codec, Tag tag, HolderLookup.Provider provider)
	{
		return codec.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag).result();
	}

	public static Tag save(ItemStack stack, HolderLookup.Provider provider)
	{
		return encode(ItemStack.CODEC, stack, provider);
	}

	public static Tag saveOptional(ItemStack stack, HolderLookup.Provider provider)
	{
		return stack.isEmpty()?new CompoundTag(): encode(ItemStack.CODEC, stack, provider);
	}

	public static Optional<ItemStack> parseStack(HolderLookup.Provider provider, Tag tag)
	{
		return decode(ItemStack.CODEC, tag, provider);
	}

	public static ItemStack parseOptionalStack(HolderLookup.Provider provider, Tag tag)
	{
		return decode(ItemStack.OPTIONAL_CODEC, tag, provider).orElse(ItemStack.EMPTY);
	}

	public static Tag save(FluidStack stack, HolderLookup.Provider provider)
	{
		return encode(FluidStack.CODEC, stack, provider);
	}

	public static Tag saveOptional(FluidStack stack, HolderLookup.Provider provider)
	{
		return stack.isEmpty()?new CompoundTag(): encode(FluidStack.CODEC, stack, provider);
	}

	public static Optional<FluidStack> parseFluid(HolderLookup.Provider provider, Tag tag)
	{
		return decode(FluidStack.CODEC, tag, provider);
	}

	public static FluidStack parseOptionalFluid(HolderLookup.Provider provider, Tag tag)
	{
		return decode(FluidStack.OPTIONAL_CODEC, tag, provider).orElse(FluidStack.EMPTY);
	}
}
