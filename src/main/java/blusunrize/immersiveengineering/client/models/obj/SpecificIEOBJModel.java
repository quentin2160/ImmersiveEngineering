/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.client.models.obj;

import blusunrize.immersiveengineering.api.IEProperties.IEObjState;
import blusunrize.immersiveengineering.api.client.ieobj.BlockCallback;
import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallback;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.utils.Color4;
import blusunrize.immersiveengineering.client.models.obj.GeneralIEOBJModel.GroupKey;
import blusunrize.immersiveengineering.client.models.split.PolygonUtils;
import blusunrize.immersiveengineering.client.models.split.PolygonUtils.ExtraQuadData;
import blusunrize.immersiveengineering.client.utils.BakedQuadBuilder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.math.Transformation;
import malte0811.modelsplitter.model.Group;
import malte0811.modelsplitter.model.MaterialLibrary.OBJMaterial;
import malte0811.modelsplitter.model.Polygon;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The quads of an IE OBJ model for one specific callback key and shader
 */
public class SpecificIEOBJModel<T>
{
	private final GeneralIEOBJModel<T> baseModel;
	@Nonnull
	private final IEOBJCallback<T> callback;
	private final T key;
	@Nullable
	private final ShaderCase shader;
	private final IEObjState state;
	private final List<BakedQuad> quads;

	public SpecificIEOBJModel(GeneralIEOBJModel<T> baseModel, T key, @Nullable ShaderCase shader)
	{
		this.baseModel = baseModel;
		this.callback = baseModel.getCallback();
		this.key = key;
		this.shader = shader;
		this.state = callback.getIEOBJState(key);
		this.quads = buildQuads();
	}

	public List<BakedQuad> getQuads()
	{
		GlobalTempData.setActiveModel(this);
		return quads;
	}

	public ItemTransform getBaseTransforms(@Nonnull ItemDisplayContext transformType)
	{
		return baseModel.getTransforms().getTransform(transformType);
	}

	public boolean isDynamic()
	{
		return baseModel.isDynamic();
	}

	private List<BakedQuad> buildQuads()
	{
		List<BakedQuad> quads = Lists.newArrayList();
		// Callbacks depending on the layer decide per layer which groups are rendered in that layer, otherwise the
		// layer is derived from the textures
		List<ChunkSectionLayer> layers = baseModel.getLayers();
		List<ChunkSectionLayer> passes = new ArrayList<>();
		if(BlockCallback.castOrDefault(callback).dependsOnLayer()&&layers!=null)
			passes.addAll(layers);
		else
			passes.add(null);
		for(ChunkSectionLayer layer : passes)
			for(Entry<String, Group<OBJMaterial>> groupName : baseModel.getGroups().entrySet())
			{
				List<ShadedQuads> temp = addQuadsForGroup(groupName.getKey(), groupName.getValue(), layer, true);
				quads.addAll(
						temp.stream()
								.map(ShadedQuads::quadsInLayer)
								.flatMap(List::stream)
								.filter(Objects::nonNull)
								.toList()
				);
			}

		quads = callback.modifyQuads(key, quads);
		return ImmutableList.copyOf(quads);
	}

	public List<ShadedQuads> addQuadsForGroup(String groupName, Group<OBJMaterial> group, boolean allowCaching)
	{
		return addQuadsForGroup(groupName, group, null, allowCaching);
	}

	public List<ShadedQuads> addQuadsForGroup(
			String groupName, Group<OBJMaterial> group, @Nullable ChunkSectionLayer layer, boolean allowCaching
	)
	{
		GroupKey<T> cacheKey = new GroupKey<>(key, shader, layer, groupName);
		if(allowCaching)
		{
			List<ShadedQuads> cached = baseModel.getGroupCache().getIfPresent(cacheKey);
			if(cached!=null)
				return cached;
		}
		final int numPasses;
		if(shader!=null)
			numPasses = shader.getLayers().length;
		else
			numPasses = 1;
		List<ShadedQuads> ret = new ArrayList<>();
		Transformation optionalTransform = baseModel.getSprite().transformation();
		optionalTransform = callback.applyTransformations(key, groupName, optionalTransform);

		final MaterialSpriteGetter<T> spriteGetter = new MaterialSpriteGetter<>(
				baseModel.getSprites(), baseModel.getParticleIcon(), groupName, callback, key, shader
		);
		final MaterialColorGetter<T> colorGetter = new MaterialColorGetter<>(groupName, callback, key, shader);
		final TextureCoordinateRemapper coordinateRemapper = new TextureCoordinateRemapper(shader);

		if(state.visibility().isVisible(groupName)&&callback.shouldRenderGroup(key, groupName, layer))
			for(int pass = 0; pass < numPasses; ++pass)
				if(shader==null||shader.shouldRenderGroupForPass(groupName, pass))
				{
					List<BakedQuad> quads = new ArrayList<>();
					spriteGetter.setRenderPass(pass);
					colorGetter.setRenderPass(pass);
					coordinateRemapper.setRenderPass(pass);
					ShaderLayer shaderLayer = shader!=null?shader.getLayers()[pass]: new ShaderLayer(Identifier.withDefaultNamespace("missing/no"), -1)
					{
						@Override
						public RenderType getRenderType(RenderType baseType)
						{
							return baseType;
						}
					};
					addGroupQuads(
							group, quads::add, spriteGetter, colorGetter, coordinateRemapper,
							state.transform().compose(optionalTransform.blockCenterToCorner()), layer, shaderLayer
					);
					ret.add(new ShadedQuads(shaderLayer, quads));
				}
		if(allowCaching)
			baseModel.getGroupCache().put(cacheKey, ret);
		return ret;
	}

	/**
	 * Yep, this is 90% a copy of ModelObject.addQuads. We need custom hooks in there, so we copy the rest around it.
	 */
	private void addGroupQuads(Group<OBJMaterial> group, Consumer<BakedQuad> out,
							   MaterialSpriteGetter<?> spriteGetter, MaterialColorGetter<?> colorGetter,
							   TextureCoordinateRemapper coordinateRemapper,
							   Transformation transform, @Nullable ChunkSectionLayer layer, ShaderLayer shaderLayer)
	{
		for(Polygon<OBJMaterial> face : group.getFaces())
		{
			OBJMaterial mat = face.getTexture();
			if(mat==null)
				continue;
			TextureAtlasSprite texture = spriteGetter.apply(mat.name(), mat.map_Kd());
			Color4 colorTint = colorGetter.apply(mat.name(), Color4.WHITE);
			boolean translucent = colorTint.a() < 1||texture.transparency().hasTranslucent();
			RenderType itemType = shaderLayer.getRenderType(BakedQuadBuilder.defaultItemType(texture, translucent));

			Polygon<OBJMaterial> remappedFace = coordinateRemapper.remapCoord(face);
			if(remappedFace!=null)
				out.accept(PolygonUtils.toBakedQuad(
						remappedFace.getPoints(), new ExtraQuadData(texture, colorTint, layer, itemType), transform,
						callback.useAbsoluteUV(key, mat.name()), callback.shadeQuads(key, mat.name())
				));
		}
	}

	public Map<String, Group<OBJMaterial>> getGroups()
	{
		return baseModel.getGroups();
	}

	@Nonnull
	public IEOBJCallback<T> getCallback()
	{
		return callback;
	}

	public T getKey()
	{
		return key;
	}

	public record ShadedQuads(ShaderLayer layer, List<BakedQuad> quadsInLayer)
	{
	}
}
