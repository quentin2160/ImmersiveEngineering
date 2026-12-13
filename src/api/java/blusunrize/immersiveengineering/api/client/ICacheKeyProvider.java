/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.api.client;



/**
 * Implement in IBakedModel when using dynamic split models. Models with equivalent cache keys will only be queried
 * and split once
 */

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * 26.1: block models are BlockStateModels producing parts; quads carry their own render layer. The cache key therefore
 * no longer depends on the side or render layer.
 */
public interface ICacheKeyProvider<K> extends DynamicBlockStateModel
{
	/**
	 * @return all quads (culled and unculled) for the given key. Culling is not supported by cached models.
	 */
	List<BakedQuad> getQuads(K key);

	@Nullable
	K getKey(@Nullable BlockState state, @Nonnull RandomSource rand, @Nonnull ModelData extraData);

	boolean useAmbientOcclusion();

	@Override
	default void collectParts(
			BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts
	)
	{
		K key = getKey(state, random, level.getModelData(pos));
		QuadCollection.Builder quads = new QuadCollection.Builder();
		for(BakedQuad quad : getQuads(key))
			quads.addUnculledFace(quad);
		parts.add(new SimpleModelWrapper(quads.build(), useAmbientOcclusion(), particleMaterial()));
	}
}
