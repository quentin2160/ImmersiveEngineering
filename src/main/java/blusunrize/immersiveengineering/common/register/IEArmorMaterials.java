/*
 * BluSunrize
 * Copyright (c) 2024
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.register;

import blusunrize.immersiveengineering.api.utils.RegistryIds;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.resources.ResourceKey;
import blusunrize.immersiveengineering.api.EnumMetals;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.IETags;
import blusunrize.immersiveengineering.api.Lib;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;


/**
 * 26.1: armor materials are plain records (no registry), textures come from equipment assets
 * (assets/immersiveengineering/equipment/*.json, TODO: generate them)
 */
public class IEArmorMaterials
{
	public static final ResourceKey<EquipmentAsset> FARADAY_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, IEApi.ieLoc("faraday"));
	public static final ResourceKey<EquipmentAsset> STEEL_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, IEApi.ieLoc("steel"));

	// Durability multipliers reproduce the per-piece values IE used before (e.g. steel helmet 11*21=231)
	public static final ArmorMaterial FARADAY = new ArmorMaterial(
			1,
			Map.of(ArmorType.BOOTS, 1, ArmorType.HELMET, 1, ArmorType.LEGGINGS, 2, ArmorType.CHESTPLATE, 3),
			0,
			SoundEvents.ARMOR_EQUIP_CHAIN,
			0,
			0,
			IETags.getTagsFor(EnumMetals.ALUMINUM).plate,
			FARADAY_ASSET
	);
	public static final ArmorMaterial STEEL = new ArmorMaterial(
			21,
			Map.of(ArmorType.BOOTS, 2, ArmorType.HELMET, 2, ArmorType.LEGGINGS, 6, ArmorType.CHESTPLATE, 7),
			10,
			SoundEvents.ARMOR_EQUIP_IRON,
			0,
			0,
			IETags.getTagsFor(EnumMetals.STEEL).ingot,
			STEEL_ASSET
	);

	public static void init(IEventBus modBus)
	{
	}

	public static Item.Properties getProperties(ArmorMaterial material, ArmorType type)
	{
		if(material.enchantmentValue() > 0)
			return RegistryIds.itemProperties().humanoidArmor(material, type);
		// vanilla rejects an enchantment value of 0, so build the non-enchantable variant by hand
		return RegistryIds.itemProperties()
				.durability(type.getDurability(material.durability()))
				.attributes(material.createAttributes(type))
				.component(
						DataComponents.EQUIPPABLE,
						Equippable.builder(type.getSlot()).setEquipSound(material.equipSound()).setAsset(material.assetId()).build()
				)
				.repairable(material.repairIngredient());
	}
}
