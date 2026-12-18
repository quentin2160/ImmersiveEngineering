/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Optional;

/**
 * Replaces the item with a random one of the given set, keeping the count (used for villager trades)
 */
public class RandomItemLootFunction extends LootItemConditionalFunction
{
	public static final MapCodec<RandomItemLootFunction> CODEC = RecordCodecBuilder.mapCodec(
			inst -> commonFields(inst)
					.and(RegistryCodecs.homogeneousList(Registries.ITEM).fieldOf("items").forGetter(f -> f.items))
					.apply(inst, RandomItemLootFunction::new)
	);

	private final HolderSet<Item> items;

	public RandomItemLootFunction(List<LootItemCondition> conditions, HolderSet<Item> items)
	{
		super(conditions);
		this.items = items;
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context)
	{
		Optional<Holder<Item>> item = items.getRandomElement(context.getRandom());
		return item.map(h -> stack.transmuteCopy(h.value(), stack.getCount())).orElse(stack);
	}

	@Override
	public MapCodec<? extends LootItemConditionalFunction> codec()
	{
		return CODEC;
	}
}
