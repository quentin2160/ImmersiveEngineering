/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.obj;

import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallback;
import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.models.IEDynamicGeometry;
import malte0811.modelsplitter.model.MaterialLibrary.OBJMaterial;
import malte0811.modelsplitter.model.OBJModel;
import malte0811.modelsplitter.model.Polygon;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record IEOBJModel(
		OBJModel<OBJMaterial> base, boolean dynamic, IEOBJCallback<?> callback, @Nullable List<ChunkSectionLayer> layers
) implements IEDynamicGeometry
{
	@Override
	public BakedIEModel bakeDynamic(
			TextureSlots textures, ModelBaker baker, ModelState state, ModelDebugName name, ContextMap properties,
			ItemTransforms transforms
	)
	{
		// Resolve all textures referenced by the OBJ materials up front
		Map<String, TextureAtlasSprite> sprites = new HashMap<>();
		for(var group : base.getFacesByGroup().values())
			for(Polygon<OBJMaterial> face : group.getFaces())
			{
				OBJMaterial mat = face.getTexture();
				if(mat!=null&&mat.map_Kd()!=null)
					sprites.computeIfAbsent(mat.map_Kd(), texture -> resolveTexture(texture, textures, baker, name));
			}
		TextureAtlasSprite particle = baker.materials().resolveSlot(textures, "particle", name).sprite();
		return new GeneralIEOBJModel<>(callback, base, sprites, particle, state, dynamic, layers, transforms);
	}

	private static TextureAtlasSprite resolveTexture(String texture, TextureSlots textures, ModelBaker baker, ModelDebugName name)
	{
		if(texture.startsWith("#"))
			return baker.materials().resolveSlot(textures, texture.substring(1), name).sprite();
		else
			return baker.materials().get(new Material(Identifier.parse(texture)), name).sprite();
	}
}
