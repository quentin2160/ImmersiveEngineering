/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.common.items.IEItemInterfaces.IColouredItem;
import blusunrize.immersiveengineering.api.Lib;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Development helper for the 26.1 port: dumps information about all IE items (used to generate item model
 * definitions) when started with -Die.dumpItems=path
 */
public class DevItemDump
{
	public static void dumpIfRequested()
	{
		String target = System.getProperty("ie.dumpItems");
		if(target==null)
			return;
		JsonArray all = new JsonArray();
		for(Item item : BuiltInRegistries.ITEM)
		{
			if(!BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Lib.MODID))
				continue;
			JsonObject obj = new JsonObject();
			obj.addProperty("id", BuiltInRegistries.ITEM.getKey(item).toString());
			obj.addProperty("class", item.getClass().getName());
			obj.addProperty("coloured", item instanceof IColouredItem);
			if(item instanceof BlockItem blockItem)
				obj.addProperty("block", BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString());
			all.add(obj);
		}
		try
		{
			Files.writeString(Path.of(target), all.toString());
		} catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}
}
