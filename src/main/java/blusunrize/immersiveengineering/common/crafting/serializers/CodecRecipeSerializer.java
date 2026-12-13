/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.crafting.serializers;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * RecipeSerializer became a final record in 26.1; IE's serializer classes now produce one
 */
public interface CodecRecipeSerializer<R extends Recipe<?>>
{
	MapCodec<R> codec();

	StreamCodec<RegistryFriendlyByteBuf, R> streamCodec();

	default RecipeSerializer<R> vanilla()
	{
		return new RecipeSerializer<>(codec(), streamCodec());
	}
}
