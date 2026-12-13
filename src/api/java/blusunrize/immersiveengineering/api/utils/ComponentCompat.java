/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.utils;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import javax.annotation.Nullable;

/**
 * Replacement for the removed Component.Serializer JSON helpers
 */
public final class ComponentCompat
{
	private ComponentCompat()
	{
	}

	@Nullable
	public static Component fromJson(String json, HolderLookup.Provider provider)
	{
		if(json==null||json.isEmpty())
			return null;
		return ComponentSerialization.CODEC.parse(provider.createSerializationContext(JsonOps.INSTANCE), JsonParser.parseString(json))
				.result().orElse(null);
	}

	public static String toJson(Component component, HolderLookup.Provider provider)
	{
		return ComponentSerialization.CODEC.encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), component)
				.getOrThrow().toString();
	}
}
