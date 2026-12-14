/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import blusunrize.immersiveengineering.api.ApiUtils;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextMap;
import net.neoforged.neoforge.client.model.ExtendedUnbakedGeometry;
import net.neoforged.neoforge.model.data.ModelData;

/**
 * Geometry of IE's custom model loaders. Vanilla only bakes geometry into static quads; block state variants using
 * such a model are baked into a dynamic {@link BakedIEModel} instead (see SingleVariantMixin), and IE item models and
 * standalone models do the same.
 */
public interface IEDynamicGeometry extends ExtendedUnbakedGeometry
{
	BakedIEModel bakeDynamic(
			TextureSlots textures, ModelBaker baker, ModelState state, ModelDebugName name, ContextMap properties,
			ItemTransforms transforms
	);

	static BakedIEModel bakeDynamic(ResolvedModel model, ModelBaker baker, ModelState state)
	{
		IEDynamicGeometry geometry = (IEDynamicGeometry)model.getTopGeometry();
		return geometry.bakeDynamic(
				model.getTopTextureSlots(), baker, state, model, model.getTopAdditionalProperties(), model.getTopTransforms()
		);
	}

	/**
	 * Bakes any model into a {@link BakedIEModel}: IE models keep their dynamic behavior, all others are wrapped with
	 * their static quads
	 */
	static BakedIEModel bakeAny(ResolvedModel model, ModelBaker baker, ModelState state)
	{
		if(model.getTopGeometry() instanceof IEDynamicGeometry)
			return bakeDynamic(model, baker, state);
		TextureSlots slots = model.getTopTextureSlots();
		QuadCollection quads = model.bakeTopGeometry(slots, baker, state);
		TextureAtlasSprite particle = model.resolveParticleMaterial(slots, baker).sprite();
		boolean ao = model.getTopAmbientOcclusion();
		return new BakedIEModel()
		{
			@Override
			public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction side, RandomSource rand, ModelData extraData)
			{
				return quads.getQuads(side);
			}

			@Override
			public TextureAtlasSprite getParticleIcon()
			{
				return particle;
			}

			@Override
			public boolean useAmbientOcclusion()
			{
				return ao;
			}
		};
	}

	/**
	 * Static fallback used by vanilla code paths (e.g. plain "minecraft:model" item models)
	 */
	@Override
	default QuadCollection bake(TextureSlots textures, ModelBaker baker, ModelState state, ModelDebugName name, ContextMap properties)
	{
		ItemTransforms transforms = name instanceof ResolvedModel resolved?resolved.getTopTransforms(): ItemTransforms.NO_TRANSFORMS;
		BakedIEModel model = bakeDynamic(textures, baker, state, name, properties, transforms);
		QuadCollection.Builder quads = new QuadCollection.Builder();
		for(BakedQuad quad : model.getQuads(null, null, ApiUtils.RANDOM_SOURCE, ModelData.EMPTY))
			quads.addUnculledFace(quad);
		for(Direction side : Direction.values())
			for(BakedQuad quad : model.getQuads(null, side, ApiUtils.RANDOM_SOURCE, ModelData.EMPTY))
				quads.addCulledFace(side, quad);
		return quads.build();
	}
}
