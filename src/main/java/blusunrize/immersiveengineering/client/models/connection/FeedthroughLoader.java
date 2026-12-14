/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.connection;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.models.GeometryModelLoader;
import blusunrize.immersiveengineering.client.models.IEDynamicGeometry;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;

public class FeedthroughLoader extends GeometryModelLoader<FeedthroughLoader.FeedthroughModelRaw>
{
	public static final Identifier LOCATION = IEApi.ieLoc("feedthrough");

	@Override
	protected FeedthroughModelRaw readGeometry(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException
	{
		return new FeedthroughModelRaw();
	}

	public static class FeedthroughModelRaw implements IEDynamicGeometry
	{
		@Override
		public BakedIEModel bakeDynamic(
				TextureSlots textures, ModelBaker baker, ModelState state, ModelDebugName name, ContextMap properties,
				ItemTransforms transforms
		)
		{
			return new FeedthroughModel();
		}
	}
}
