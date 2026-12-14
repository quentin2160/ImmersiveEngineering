/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.obj;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.client.ieobj.DefaultCallback;
import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallback;
import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallbacks;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import malte0811.modelsplitter.model.MaterialLibrary.OBJMaterial;
import malte0811.modelsplitter.model.OBJModel;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import blusunrize.immersiveengineering.client.models.GeometryModelLoader;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class IEOBJLoader extends GeometryModelLoader<IEOBJModel>
{
	public static final Identifier LOADER_NAME = IEApi.ieLoc("ie_obj");
	public static final String MODEL_KEY = "model";
	public static final String CALLBACKS_KEY = "callbacks";
	public static final String DYNAMIC_KEY = "dynamic";
	public static final String LAYERS_KEY = "layers";
	public static final IEOBJLoader instance = new IEOBJLoader();

	@Override
	protected IEOBJModel readGeometry(
			JsonObject modelContents, JsonDeserializationContext deserializationContext
	) throws JsonParseException
	{
		Identifier modelLoc = toRL(modelContents.get(MODEL_KEY).getAsString(), null);
		try(InputStream input = getStream(modelLoc))
		{
			OBJModel<OBJMaterial> model = OBJModel.readFromStream(input, s -> getStream(toRL(s, modelLoc)))
					.quadify()
					.recomputeZeroNormals();
			IEOBJCallback<?> callback;
			if(modelContents.has(CALLBACKS_KEY))
			{
				String key = modelContents.get(CALLBACKS_KEY).getAsString();
				callback = IEOBJCallbacks.getCallback(Identifier.parse(key));
			}
			else
				callback = DefaultCallback.INSTANCE;
			final boolean dynamic = modelContents.has(DYNAMIC_KEY)&&modelContents.get(DYNAMIC_KEY).getAsBoolean();
			List<ChunkSectionLayer> layers = null;
			if(modelContents.has(LAYERS_KEY))
			{
				layers = new ArrayList<>();
				for(final JsonElement entry : modelContents.getAsJsonArray(LAYERS_KEY))
					layers.add(parseLayer(Identifier.parse(entry.getAsString())));
			}
			return new IEOBJModel(model, dynamic, callback, layers);
		} catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	private static ChunkSectionLayer parseLayer(Identifier name)
	{
		return switch(name.getPath())
		{
			case "translucent" -> ChunkSectionLayer.TRANSLUCENT;
			case "cutout", "cutout_mipped" -> ChunkSectionLayer.CUTOUT;
			default -> ChunkSectionLayer.SOLID;
		};
	}

	private static Identifier toRL(String name, @Nullable Identifier basePath)
	{
		if(name.contains(":"))
			return Identifier.parse(name);
		else if(basePath!=null)
		{
			String baseDir = basePath.getPath().substring(0, basePath.getPath().lastIndexOf('/')+1);
			return basePath.withPath(baseDir+name);
		}
		else
			return ImmersiveEngineering.rl(name);
	}

	private InputStream getStream(Identifier path)
	{
		try
		{
			return Minecraft.getInstance().getResourceManager().getResource(path).orElseThrow().open();
		} catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}
}
