/*
 * BluSunrize
 * Copyright (c) 2022
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.mirror;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.client.models.GeometryModelLoader;
import blusunrize.immersiveengineering.client.utils.ModelUtils;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;

import java.util.List;

public class MirroredModelLoader extends GeometryModelLoader<MirroredGeometry>
{
	public static final String INNER_MODEL = "inner_model";
	public static final Identifier ID = ImmersiveEngineering.rl("mirror");

	@Override
	protected MirroredGeometry readGeometry(
			JsonObject modelContents, JsonDeserializationContext deserializationContext
	) throws JsonParseException
	{
		JsonElement innerJson = modelContents.get(INNER_MODEL);
		UnbakedModel baseModel = deserializationContext.deserialize(innerJson, UnbakedModel.class);
		return new MirroredGeometry(baseModel);
	}

	public static List<BakedQuad> reversedQuads(List<BakedQuad> quads)
	{
		return quads.stream()
				.map(ModelUtils::reverseOrder)
				.toList();
	}
}
