/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.loot;

import blusunrize.immersiveengineering.api.excavator.ExcavatorHandler;
import blusunrize.immersiveengineering.api.excavator.MineralVein;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the stack into a map to a nearby mineral vein not yet sold by this trader. Returns an empty stack (dropping the
 * villager trade) if there is none.
 */
public class OreveinMapLootFunction extends LootItemConditionalFunction
{
	public static final MapCodec<OreveinMapLootFunction> CODEC = RecordCodecBuilder.mapCodec(
			inst -> commonFields(inst).apply(inst, OreveinMapLootFunction::new)
	);
	private static final int SEARCH_RADIUS = 16*16;
	private static final String TRADER_SOLD_KEY = "immersiveengineering:mapped_veins";

	public OreveinMapLootFunction(List<LootItemCondition> conditions)
	{
		super(conditions);
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context)
	{
		Entity trader = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
		ServerLevel level = context.getLevel();
		if(trader==null)
			return ItemStack.EMPTY;
		// extract list of already sold veins from the trader
		CompoundTag traderData = trader.getPersistentData();
		List<Long> soldMaps = new ArrayList<>();
		for(long l : traderData.getLongArray(TRADER_SOLD_KEY).orElse(new long[0]))
			soldMaps.add(l);
		// get veins in 16 chunk radius, ordered by their rarity (lowest weight first)
		List<MineralVein> veins = ExcavatorHandler.findVeinsForVillager(level, trader.blockPosition(), SEARCH_RADIUS, soldMaps);
		if(veins.isEmpty())
			return ItemStack.EMPTY;
		// select random vein from top 10
		MineralVein vein = veins.get(context.getRandom().nextInt(Math.min(10, veins.size())));
		ColumnPos veinPos = vein.getPos();
		soldMaps.add(veinPos.toLong());
		traderData.putLongArray(TRADER_SOLD_KEY, soldMaps.stream().mapToLong(Long::longValue).toArray());
		// build map
		BlockPos blockPos = new BlockPos(veinPos.x(), 64, veinPos.z());
		ItemStack map = MapItem.create(level, blockPos.getX(), blockPos.getZ(), (byte)1, true, true);
		map.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.LOCK);
		MapItemSavedData.addTargetDecoration(map, blockPos, "ie:coresample_treasure", MapDecorationTypes.RED_X);
		map.set(DataComponents.ITEM_NAME, Component.translatable("item.immersiveengineering.map_orevein"));
		map.set(DataComponents.LORE, new ItemLore(List.of(
				Component.translatable(vein.getMineral(level).getTranslationKey(vein.getMineralName()))
		)));
		return map;
	}

	@Override
	public MapCodec<? extends LootItemConditionalFunction> codec()
	{
		return CODEC;
	}
}
