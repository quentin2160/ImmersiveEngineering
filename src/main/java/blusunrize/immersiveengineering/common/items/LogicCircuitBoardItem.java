/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.utils.RegistryIds;
import blusunrize.immersiveengineering.api.utils.TooltipCompat;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;

import blusunrize.immersiveengineering.api.tool.LogicCircuitHandler.LogicCircuitInstruction;
import blusunrize.immersiveengineering.common.register.IEDataComponents;
import blusunrize.immersiveengineering.common.register.IEItems.Misc;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class LogicCircuitBoardItem extends IEBaseItem
{
	public LogicCircuitBoardItem()
	{
		super(RegistryIds.itemProperties().stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag)
	{
		List<Component> list = TooltipCompat.forward(tooltipAdder);
		LogicCircuitInstruction instruction = stack.get(IEDataComponents.CIRCUIT_INSTRUCTION);
		if(instruction!=null)
			list.add(instruction.getFormattedString());
	}

	public static ItemStack buildCircuitBoard(LogicCircuitInstruction instruction)
	{
		ItemStack stack = new ItemStack(Misc.LOGIC_CIRCUIT_BOARD.get());
		stack.set(IEDataComponents.CIRCUIT_INSTRUCTION, instruction);
		return stack;
	}
}