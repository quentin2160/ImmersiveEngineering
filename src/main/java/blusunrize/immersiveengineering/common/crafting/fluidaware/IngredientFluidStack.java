/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.crafting.fluidaware;

import blusunrize.immersiveengineering.api.utils.CapabilityUtils;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import blusunrize.immersiveengineering.api.utils.transfer.LegacyCapabilities;
import blusunrize.immersiveengineering.api.fluid.FluidUtils;
import blusunrize.immersiveengineering.common.register.IEIngredients;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * @author BluSunrize - 03.07.2017
 */
public record IngredientFluidStack(SizedFluidIngredient fluidIngredient) implements ICustomIngredient
{
	// 26.1: the flat "tag"/"fluid" + "amount" format was dropped together with Neo's Single/TagFluidIngredient,
	// recipes now use {"ingredient": <sized fluid ingredient>} (TODO: regenerate recipe data)
	public static final MapCodec<IngredientFluidStack> MAP_CODEC = SizedFluidIngredient.CODEC.fieldOf("ingredient").xmap(
			IngredientFluidStack::new, IngredientFluidStack::fluidIngredient
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, IngredientFluidStack> STREAM_CODEC = SizedFluidIngredient.STREAM_CODEC.map(
			IngredientFluidStack::new, IngredientFluidStack::fluidIngredient
	);

	public IngredientFluidStack(TagKey<Fluid> tag, int amount)
	{
		this(new SizedFluidIngredient(blusunrize.immersiveengineering.api.utils.IngredientUtils.fluidTag(tag), amount));
	}

	@Nonnull
	@Override
	public Stream<Holder<Item>> items()
	{
		return this.fluidIngredient.ingredient().fluids().stream()
				.map(fluid -> FluidUtil.getFilledBucket(new FluidStack(fluid, FluidType.BUCKET_VOLUME)))
				.filter(s -> !s.isEmpty())
				.map(ItemStack::typeHolder);
	}

	@Override
	public boolean test(@Nullable ItemStack stack)
	{
		if(stack==null||stack.isEmpty())
			return false;
		Optional<FluidStack> fluid = FluidUtils.getFluidContained(stack);
		return fluid.isPresent()&&fluidIngredient.test(fluid.get());
	}

	@Override
	public boolean isSimple()
	{
		return false;
	}

	public ItemStack getExtractedStack(ItemStack input)
	{
		IFluidHandlerItem handler = CapabilityUtils.getFluidHandler(input.copyWithCount(1));
		if(handler!=null)
		{
			handler.drain(fluidIngredient.amount(), FluidAction.EXECUTE);
			return handler.getContainer();
		}
		ItemStackTemplate remainder = input.getItem().getCraftingRemainder(input);
		return remainder!=null?remainder.create(): ItemStack.EMPTY;
	}

	@Override
	public IngredientType<?> getType()
	{
		return IEIngredients.FLUID_STACK.value();
	}
}
