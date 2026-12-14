/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.ResolvableModel;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;

/**
 * Adapter from the old geometry loaders (which only read the custom geometry) to 26.1 model loaders, which have to
 * return a full unbaked model including parent, textures and display transforms
 */
public abstract class GeometryModelLoader<G extends UnbakedGeometry> implements UnbakedModelLoader<GeometryModelLoader.GeometryModel<G>>
{
	protected abstract G readGeometry(JsonObject json, JsonDeserializationContext context) throws JsonParseException;

	@Override
	public GeometryModel<G> read(JsonObject json, JsonDeserializationContext context) throws JsonParseException
	{
		return new GeometryModel<>(StandardModelParameters.parse(json, context), readGeometry(json, context));
	}

	public static class GeometryModel<G extends UnbakedGeometry> extends AbstractUnbakedModel
	{
		private final G geometry;

		public GeometryModel(StandardModelParameters parameters, G geometry)
		{
			super(parameters);
			this.geometry = geometry;
		}

		@Override
		public G geometry()
		{
			return geometry;
		}

		@Override
		public void resolveDependencies(Resolver resolver)
		{
			super.resolveDependencies(resolver);
			// Geometries with nested models (e.g. split models) need their dependencies resolved too
			if(geometry instanceof ResolvableModel resolvable)
				resolvable.resolveDependencies(resolver);
		}
	}
}
