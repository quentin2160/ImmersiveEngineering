/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models;

import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import blusunrize.immersiveengineering.api.ApiUtils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * 26.1 replacement for the old IE BakedModel base: a block state model that produces its quads dynamically. Quads
 * carry their own chunk layer, so the old per-layer queries are gone. Items use {@link #getItemQuads}.
 */
public abstract class BakedIEModel implements DynamicBlockStateModel
{
	public abstract List<BakedQuad> getQuads(
			@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand, @Nonnull ModelData extraData
	);

	public final List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand)
	{
		return getQuads(state, side, rand, ModelData.EMPTY);
	}

	public abstract TextureAtlasSprite getParticleIcon();

	public boolean useAmbientOcclusion()
	{
		return true;
	}

	/**
	 * @return item display transforms to use instead of the ones of the model JSON, or null
	 */
	@Nullable
	public ItemTransforms getTransforms()
	{
		return null;
	}

	/**
	 * Called with the block entity model data before the quads are queried for a placed block
	 */
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData blockEntityData)
	{
		return blockEntityData;
	}

	/**
	 * @return the quads to render for the given item stack
	 */
	public List<BakedQuad> getItemQuads(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder)
	{
		return getQuads(null, null, ApiUtils.RANDOM_SOURCE, ModelData.EMPTY);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts)
	{
		ModelData data = getModelData(level, pos, state, level.getModelData(pos));
		parts.add(makePart(state, random, data));
	}

	public BlockStateModelPart makePart(@Nullable BlockState state, RandomSource random, ModelData data)
	{
		QuadCollection.Builder quads = new QuadCollection.Builder();
		for(BakedQuad quad : getQuads(state, null, random, data))
			quads.addUnculledFace(quad);
		for(Direction side : Direction.values())
			for(BakedQuad quad : getQuads(state, side, random, data))
				quads.addCulledFace(side, quad);
		return new SimpleModelWrapper(quads.build(), useAmbientOcclusion(), particleMaterial());
	}

	@Override
	public Material.Baked particleMaterial()
	{
		return new Material.Baked(getParticleIcon(), false);
	}

	@Override
	public int materialFlags()
	{
		return 0;
	}
}
