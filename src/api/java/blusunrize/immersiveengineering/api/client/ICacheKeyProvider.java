/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.api.client;

import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Implement in dynamic models when using dynamic split models. Models with equivalent cache keys will only be queried
 * and split once.
 * 26.1: quads carry their own render layer and cached models put everything in the unculled quads, so the key no
 * longer depends on the side or render layer.
 */
public interface ICacheKeyProvider<K>
{
	/**
	 * @return all quads for the given key
	 */
	List<BakedQuad> getQuads(K key);

	@Nullable
	K getKey(@Nullable BlockState state, @Nonnull RandomSource rand, @Nonnull ModelData extraData);
}
