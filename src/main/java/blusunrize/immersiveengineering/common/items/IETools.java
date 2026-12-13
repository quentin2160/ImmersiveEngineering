/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.api.utils.RegistryIds;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.function.Supplier;

import static net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID;
import static net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID;

public class IETools
{
	public static Supplier<Item> createShovel(ToolMaterial tier)
	{
		return () -> new ShovelItem(tier, 1.5f, -3, RegistryIds.itemProperties());
	}

	public static Supplier<Item> createAxe(ToolMaterial tier)
	{
		return () -> new AxeItem(tier, 6, -3.1f, RegistryIds.itemProperties());
	}

	public static Supplier<Item> createPickaxe(ToolMaterial tier)
	{
		return () -> new Item(RegistryIds.itemProperties().pickaxe(tier, 1, -2.8f));
	}

	public static Supplier<Item> createSword(ToolMaterial tier)
	{
		return () -> new Item(RegistryIds.itemProperties().sword(tier, 3, -2.4f));
	}

	public static Supplier<Item> createHoe(ToolMaterial tier)
	{
		return () -> new HoeItem(tier, -2, -1, RegistryIds.itemProperties());
	}
}
