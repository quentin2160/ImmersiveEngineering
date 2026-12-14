/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import javax.annotation.Nullable;
import java.util.List;

@SuppressWarnings("removal")
public class CapabilityUtils
{
	public static @Nullable IItemHandler findItemHandlerAtPos(
			Level world, BlockPos pos, Direction side, boolean allowCart
	)
	{
		IItemHandler blockHandler = getItemHandler(world, pos, side);
		if(blockHandler!=null||!allowCart||!BaseRailBlock.isRail(world, pos))
			return blockHandler;
		List<Entity> list = world.getEntities((Entity)null, new AABB(pos), entity -> entity instanceof AbstractMinecart);
		if(!list.isEmpty())
			return getItemHandler(list.get(world.getRandom().nextInt(list.size())));
		return null;
	}

	// Legacy views of the 1.21.9+ transfer capabilities, so the (non-transactional) IE logic can keep using them

	public static @Nullable IItemHandler getItemHandler(Level level, BlockPos pos, @Nullable Direction side)
	{
		ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, side);
		return handler!=null?IItemHandler.of(handler): null;
	}

	public static @Nullable IItemHandler getItemHandler(Entity entity)
	{
		ResourceHandler<ItemResource> handler = entity.getCapability(Capabilities.Item.ENTITY, null);
		return handler!=null?IItemHandler.of(handler): null;
	}

	public static @Nullable IItemHandler getItemHandler(ItemStack stack)
	{
		ResourceHandler<ItemResource> handler = accessFor(stack).getCapability(Capabilities.Item.ITEM);
		return handler!=null?IItemHandler.of(handler): null;
	}

	public static @Nullable IFluidHandler getFluidHandler(Level level, BlockPos pos, @Nullable Direction side)
	{
		return FluidUtil.getFluidHandler(level, pos, side).orElse(null);
	}

	public static @Nullable IFluidHandler getFluidHandler(Entity entity, @Nullable Direction side)
	{
		ResourceHandler<FluidResource> handler = entity.getCapability(Capabilities.Fluid.ENTITY, side);
		return handler!=null?IFluidHandler.of(handler): null;
	}

	public static @Nullable IFluidHandlerItem getFluidHandler(ItemStack stack)
	{
		return FluidUtil.getFluidHandler(stack).orElse(null);
	}

	public static @Nullable IEnergyStorage getEnergyStorage(Level level, BlockPos pos, @Nullable Direction side)
	{
		EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, pos, side);
		return handler!=null?IEnergyStorage.of(handler): null;
	}

	public static @Nullable IEnergyStorage getEnergyStorage(net.minecraft.world.entity.Entity entity)
	{
		EnergyHandler handler = entity.getCapability(Capabilities.Energy.ENTITY, null);
		return handler!=null?IEnergyStorage.of(handler): null;
	}

	public static @Nullable IEnergyStorage getEnergyStorage(ItemStack stack)
	{
		EnergyHandler handler = accessFor(stack).getCapability(Capabilities.Energy.ITEM);
		return handler!=null?IEnergyStorage.of(handler): null;
	}

	/**
	 * Mirrors FluidUtil#getFluidHandler(ItemStack): changes are written back to the stack where possible
	 */
	private static ItemAccess accessFor(ItemStack stack)
	{
		var container = VanillaContainerWrapper.of(new SimpleContainer(stack)
		{
			@Override
			public void setItem(int slot, ItemStack newStack, boolean performSideEffects)
			{
				getItems().set(slot, newStack);
			}
		});
		return ItemAccess.forHandlerIndex(container, 0);
	}
}
