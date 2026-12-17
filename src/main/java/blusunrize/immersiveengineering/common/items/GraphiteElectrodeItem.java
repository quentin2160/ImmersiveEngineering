/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.utils.RegistryIds;
import blusunrize.immersiveengineering.api.utils.TooltipCompat;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;

import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.common.config.IEServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class GraphiteElectrodeItem extends IEBaseItem
{
	public GraphiteElectrodeItem()
	{
		// 26.1: stackable items can't have MAX_DAMAGE anymore, durability is handled through the overrides below
		super(RegistryIds.itemProperties().stacksTo(16));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag)
	{
		List<Component> list = TooltipCompat.forward(tooltipAdder);
		float integrity = 1-getDamage(stack)/(float)getMaxDamage(stack);
		list.add(Component.translatable(Lib.DESC_INFO+"electrodeIntegrity", String.format("%.2f", 100*integrity)).withStyle(ChatFormatting.GRAY));
	}

	// TODO 26.1: now an item component (Enchantable/Repairable), this is no longer called
	public boolean isEnchantable(ItemStack stack)
	{
		return false;
	}

	@Override
	public boolean isDamageable(ItemStack stack)
	{
		return true;
	}

	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return IEServerConfig.getOrDefault(IEServerConfig.MACHINES.arcfurnace_electrodeDamage);
	}

	@Override
	public boolean isBarVisible(ItemStack stack)
	{
		return getDamage(stack) > 0;
	}
}