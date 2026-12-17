/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.crafting.fluidaware;

import java.util.List;
import blusunrize.immersiveengineering.common.register.IEIngredients;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredientType;
import net.neoforged.neoforge.fluids.crafting.display.FluidStackSlotDisplay;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * Same as NeoForge's components fluid ingredient, but does not create fluid stacks while being parsed: in 26.1 fluid
 * components are only bound after recipes are loaded, so NeoForge's version cannot be used in recipe JSON.
 */
public class LazyComponentsFluidIngredient extends FluidIngredient
{
	public static final MapCodec<LazyComponentsFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(
			builder -> builder.group(
					HolderSetCodec.create(Registries.FLUID, BuiltInRegistries.FLUID.holderByNameCodec(), false).fieldOf("fluids").forGetter(i -> i.fluids),
					DataComponentExactPredicate.CODEC.fieldOf("components").forGetter(i -> i.components),
					Codec.BOOL.optionalFieldOf("strict", false).forGetter(i -> i.strict)
			).apply(builder, LazyComponentsFluidIngredient::new)
	);
	public static final FluidIngredientType<LazyComponentsFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);

	private final HolderSet<Fluid> fluids;
	private final DataComponentExactPredicate components;
	private final boolean strict;
	private FluidStack[] stacks;

	public LazyComponentsFluidIngredient(HolderSet<Fluid> fluids, DataComponentExactPredicate components, boolean strict)
	{
		this.fluids = fluids;
		this.components = components;
		this.strict = strict;
	}

	public List<FluidStack> getStacks(int amount)
	{
		return Stream.of(getStacks()).map(f -> f.copyWithAmount(amount)).toList();
	}

	private FluidStack[] getStacks()
	{
		if(stacks==null)
			stacks = fluids.stream()
					.map(i -> new FluidStack(i, FluidType.BUCKET_VOLUME, components.asPatch()))
					.toArray(FluidStack[]::new);
		return stacks;
	}

	@Override
	public boolean test(FluidStack stack)
	{
		if(strict)
		{
			for(FluidStack stack2 : getStacks())
				if(FluidStack.isSameFluidSameComponents(stack, stack2))
					return true;
			return false;
		}
		return this.fluids.contains(stack.typeHolder())&&this.components.test(stack);
	}

	@Override
	protected Stream<Holder<Fluid>> generateFluids()
	{
		return fluids.stream();
	}

	@Override
	public SlotDisplay display()
	{
		return new SlotDisplay.Composite(Stream.of(getStacks()).map(s -> (SlotDisplay)new FluidStackSlotDisplay(s)).toList());
	}

	@Override
	public boolean isSimple()
	{
		return false;
	}

	@Override
	public FluidIngredientType<?> getType()
	{
		return IEIngredients.LAZY_COMPONENTS_FLUID.value();
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(fluids, components, strict);
	}

	@Override
	public boolean equals(Object obj)
	{
		return obj instanceof LazyComponentsFluidIngredient other&&other.fluids.equals(fluids)&&other.components.equals(components)&&other.strict==strict;
	}
}
