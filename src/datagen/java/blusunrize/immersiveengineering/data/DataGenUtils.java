/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.data;

import com.google.common.base.Preconditions;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import blusunrize.immersiveengineering.data.compat.neoforge.ExistingFileHelper;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataGenUtils
{
	private static final Pattern MTLLIB = Pattern.compile("^mtllib\\s+(.*)$", Pattern.MULTILINE);
	private static final Pattern USEMTL = Pattern.compile("^usemtl\\s+(.*)$", Pattern.MULTILINE);
	private static final Pattern NEWMTL = Pattern.compile("^newmtl\\s+(.*)$", Pattern.MULTILINE);
	private static final Pattern MAP_KD = Pattern.compile("^map_Kd\\s+(.*)$", Pattern.MULTILINE);

	public static String getTextureFromObj(Identifier obj, ExistingFileHelper helper)
	{
		try
		{
			String prefix = "models";
			if (obj.getPath().startsWith("models/"))
				prefix = "";
			Resource objResource = helper.getResource(obj, PackType.CLIENT_RESOURCES, "", prefix);
			InputStream objStream = objResource.open();
			String fullObj = IOUtils.toString(objStream, StandardCharsets.US_ASCII);
			String libLoc = findFirstOccurrenceGroup(MTLLIB, fullObj);
			String libName = findFirstOccurrenceGroup(USEMTL, fullObj);
			Identifier libRL = relative(obj, libLoc);
			return getMTLTexture(libRL, libName, helper);
		} catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public static String getMTLTexture(Identifier mtl, String materialName, ExistingFileHelper helper)
	{
		try
		{
			Resource mtlResource = helper.getResource(mtl, PackType.CLIENT_RESOURCES, "", "models");
			String fullMtl = IOUtils.toString(mtlResource.open(), StandardCharsets.US_ASCII);
			Matcher materialMatcher = NEWMTL.matcher(fullMtl);
			while(materialMatcher.find()&&!materialMatcher.group(1).equals(materialName)) ;
			int materialStart = materialMatcher.start();
			int materialEnd;
			if(materialMatcher.find())
				materialEnd = materialMatcher.start();
			else
				materialEnd = fullMtl.length();
			String material = fullMtl.substring(materialStart, materialEnd);
			return findFirstOccurrenceGroup(MAP_KD, material);
		} catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	private static String findFirstOccurrenceGroup(Pattern pattern, String input)
	{
		Matcher matcher = pattern.matcher(input);
		Preconditions.checkArgument(matcher.find());
		return matcher.group(1);
	}

	private static Identifier relative(Identifier base, String relativePath)
	{
		String basePath = base.getPath();
		String lastDir = basePath.substring(0, basePath.lastIndexOf('/')+1);
		return base.withPath(lastDir+relativePath);
	}

	// 26.1: DataGenUtils.ingredient(TagKey) is gone; tags are referenced through (unbound) named holder sets in datagen
	public static net.minecraft.world.item.crafting.Ingredient ingredient(net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag)
	{
		return net.minecraft.world.item.crafting.Ingredient.of(net.minecraft.core.HolderSet.emptyNamed(net.minecraft.core.registries.BuiltInRegistries.ITEM, tag));
	}

	public static net.minecraft.world.item.crafting.Ingredient ingredient(net.minecraft.world.level.ItemLike item)
	{
		return net.minecraft.world.item.crafting.Ingredient.of(item);
	}

	public static net.minecraft.world.item.crafting.Ingredient ingredient(net.minecraft.world.level.ItemLike... items)
	{
		return net.minecraft.world.item.crafting.Ingredient.of(items);
	}

	public static net.minecraft.world.item.crafting.Ingredient ingredient(java.util.stream.Stream<? extends net.minecraft.world.level.ItemLike> items)
	{
		return net.minecraft.world.item.crafting.Ingredient.of(items);
	}

	public static net.minecraft.world.item.crafting.Ingredient ingredient(net.minecraft.core.HolderSet<net.minecraft.world.item.Item> items)
	{
		return net.minecraft.world.item.crafting.Ingredient.of(items);
	}

	public static net.neoforged.neoforge.fluids.crafting.FluidIngredient fluidTag(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> tag)
	{
		return net.neoforged.neoforge.fluids.crafting.FluidIngredient.of(net.minecraft.core.HolderSet.emptyNamed(net.minecraft.core.registries.BuiltInRegistries.FLUID, tag));
	}

	public static net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient sizedFluidTag(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> tag, int amount)
	{
		return new net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient(fluidTag(tag), amount);
	}

	/**
	 * Item getter for predicates, tags resolve to unbound named sets (tags aren't available in datagen)
	 */
	public static final net.minecraft.core.HolderGetter<net.minecraft.world.item.Item> ITEMS = new net.minecraft.core.HolderGetter<>()
	{
		@Override
		public java.util.Optional<net.minecraft.core.Holder.Reference<net.minecraft.world.item.Item>> get(net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item> key)
		{
			return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(key);
		}

		@Override
		public java.util.Optional<net.minecraft.core.HolderSet.Named<net.minecraft.world.item.Item>> get(net.minecraft.tags.TagKey<net.minecraft.world.item.Item> tag)
		{
			return java.util.Optional.of(net.minecraft.core.HolderSet.emptyNamed(net.minecraft.core.registries.BuiltInRegistries.ITEM, tag));
		}
	};
}
