/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.crafting.serializers;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.core.NonNullList;
import blusunrize.immersiveengineering.api.utils.codec.IEDualCodecs;
import malte0811.dualcodecs.DualCodecs;
import malte0811.dualcodecs.DualCompositeMapCodecs;
import malte0811.dualcodecs.DualMapCodec;
import blusunrize.immersiveengineering.common.crafting.DamageToolRecipe;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class DamageToolRecipeSerializer implements CodecRecipeSerializer<DamageToolRecipe>
{
	public static final DualMapCodec<RegistryFriendlyByteBuf, DamageToolRecipe> CODECS = DualCompositeMapCodecs.composite(
			DualCodecs.STRING.fieldOf("group"), ShapelessRecipe::group,
			IEDualCodecs.ITEM_STACK_TEMPLATE.fieldOf("result"), DamageToolRecipe::getResult,
			DualCodecs.INGREDIENT.fieldOf("tool"), DamageToolRecipe::getTool,
			IEDualCodecs.NONNULL_INGREDIENTS.fieldOf("ingredients"), r -> {
				NonNullList<Ingredient> withoutTool = NonNullList.create();
				withoutTool.addAll(r.getIngredients().subList(0, r.getIngredients().size()-1));
				return withoutTool;
			},
			DamageToolRecipe::new
	);

	@Override
	public MapCodec<DamageToolRecipe> codec()
	{
		return CODECS.mapCodec();
	}

	@Override
	public StreamCodec<RegistryFriendlyByteBuf, DamageToolRecipe> streamCodec()
	{
		return CODECS.streamCodec();
	}
}