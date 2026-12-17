/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.crafting;

import malte0811.dualcodecs.DualCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * 26.1: fluid components are only bound after recipes are parsed, so recipe fluid outputs are stored as templates and
 * turned into {@link FluidStack}s on first use.
 */
public class FluidOutput
{
	public static final FluidOutput EMPTY = new FluidOutput((FluidStackTemplate)null);
	public static final DualCodec<RegistryFriendlyByteBuf, FluidOutput> CODECS = new DualCodec<>(
			FluidStackTemplate.CODEC.xmap(FluidOutput::new, f -> Objects.requireNonNull(f.template)),
			FluidStack.OPTIONAL_STREAM_CODEC.map(FluidOutput::new, FluidOutput::get)
	);

	@Nullable
	private final FluidStackTemplate template;
	private FluidStack cached;

	public FluidOutput(@Nullable FluidStackTemplate template)
	{
		this.template = template;
		if(template==null)
			cached = FluidStack.EMPTY;
	}

	public FluidOutput(FluidStack stack)
	{
		this(stack.isEmpty()?null: FluidStackTemplate.fromNonEmptyStack(stack));
	}

	public FluidStack get()
	{
		if(cached==null)
			cached = Objects.requireNonNull(template).create();
		return cached;
	}

	public int getAmount()
	{
		return template!=null?template.amount(): 0;
	}

	public boolean isEmpty()
	{
		return template==null;
	}

	@Override
	public boolean equals(Object o)
	{
		return this==o||(o instanceof FluidOutput other&&Objects.equals(template, other.template));
	}

	@Override
	public int hashCode()
	{
		return Objects.hashCode(template);
	}
}
