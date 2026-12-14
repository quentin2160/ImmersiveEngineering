/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client;

import java.util.ArrayList;
import java.util.List;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.common.blocks.IEBlockInterfaces.IColouredBlock;
import blusunrize.immersiveengineering.common.items.IEItemInterfaces.IColouredItem;
import blusunrize.immersiveengineering.common.register.IEBlocks.BlockEntry;
import blusunrize.immersiveengineering.common.register.IEItems;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import javax.annotation.Nullable;

/**
 * @author BluSunrize - 03.10.2016
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = Lib.MODID)
public class IEDefaultColourHandlers
{
	/**
	 * Number of tint indices exposed for IE blocks. 26.1 tint sources are registered per tint index
	 */
	private static final int BLOCK_TINT_LAYERS = 4;

	@SubscribeEvent
	public static void registerItemTints(RegisterColorHandlersEvent.ItemTintSources ev)
	{
		// 26.1: item tints are data driven. IE item models reference this source with
		// {"type": "immersiveengineering:coloured_item", "index": <tintIndex>}
		ev.register(IEApi.ieLoc("coloured_item"), ColouredItemTint.CODEC);
	}

	@SubscribeEvent
	public static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources ev)
	{
		List<BlockTintSource> sources = new ArrayList<>();
		for(int i = 0; i < BLOCK_TINT_LAYERS; ++i)
			sources.add(new ColouredBlockTint(i));
		for(BlockEntry<?> blockEntry : BlockEntry.ALL_ENTRIES)
		{
			Block block = blockEntry.get();
			if(block instanceof IColouredBlock colouredBlock&&colouredBlock.hasCustomBlockColours())
				ev.register(sources, block);
		}
	}

	private record ColouredBlockTint(int tintIndex) implements BlockTintSource
	{
		@Override
		public int color(BlockState state)
		{
			if(state.getBlock() instanceof IColouredBlock colouredBlock)
				return colouredBlock.getRenderColour(state, null, null, tintIndex)|0xff000000;
			return 0xffffffff;
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos)
		{
			if(state.getBlock() instanceof IColouredBlock colouredBlock)
				return colouredBlock.getRenderColour(state, level, pos, tintIndex)|0xff000000;
			return 0xffffffff;
		}
	}

	public record ColouredItemTint(int tintIndex) implements ItemTintSource
	{
		public static final MapCodec<ColouredItemTint> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
				Codec.INT.optionalFieldOf("index", 0).forGetter(ColouredItemTint::tintIndex)
		).apply(inst, ColouredItemTint::new));

		@Override
		public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner)
		{
			if(stack.getItem() instanceof IColouredItem colouredItem)
				return colouredItem.getColourForIEItem(stack, tintIndex)|0xff000000;
			return 0xffffffff;
		}

		@Override
		public MapCodec<? extends ItemTintSource> type()
		{
			return CODEC;
		}
	}
}
