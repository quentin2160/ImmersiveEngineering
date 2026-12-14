/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.client.models.obj;

import blusunrize.immersiveengineering.api.client.ICacheKeyProvider;
import blusunrize.immersiveengineering.api.client.ieobj.BlockCallback;
import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallback;
import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallbacks;
import blusunrize.immersiveengineering.api.client.ieobj.ItemCallback;
import blusunrize.immersiveengineering.api.shader.CapabilityShader;
import blusunrize.immersiveengineering.api.shader.CapabilityShader.ShaderWrapper;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.models.obj.SpecificIEOBJModel.ShadedQuads;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import malte0811.modelsplitter.model.Group;
import malte0811.modelsplitter.model.MaterialLibrary.OBJMaterial;
import malte0811.modelsplitter.model.OBJModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public class GeneralIEOBJModel<T> extends BakedIEModel implements ICacheKeyProvider<GeneralIEOBJModel.ModelKey<T>>
{
	private final Cache<GroupKey<T>, List<ShadedQuads>> groupCache = CacheBuilder.newBuilder()
			.maximumSize(100)
			.build();
	private final LoadingCache<ModelKey<T>, SpecificIEOBJModel<T>> modelCache = CacheBuilder.newBuilder()
			.maximumSize(100)
			.build(CacheLoader.from(p -> new SpecificIEOBJModel<>(this, p.callbackKey(), p.shader())));
	private final IEOBJCallback<T> callback;
	private final OBJModel<OBJMaterial> baseModel;
	private final Map<String, TextureAtlasSprite> sprites;
	private final TextureAtlasSprite particles;
	private final ModelState sprite;
	private final boolean isDynamic;
	@Nullable
	private final List<ChunkSectionLayer> layers;
	private final ItemTransforms transforms;
	private final ModelProperty<T> keyProperty;

	@SuppressWarnings("unchecked")
	public GeneralIEOBJModel(
			IEOBJCallback<?> callback,
			OBJModel<OBJMaterial> baseModel,
			Map<String, TextureAtlasSprite> sprites,
			TextureAtlasSprite particles,
			ModelState sprite,
			boolean isDynamic,
			@Nullable List<ChunkSectionLayer> layers,
			ItemTransforms transforms
	)
	{
		this.callback = (IEOBJCallback<T>)callback;
		this.baseModel = baseModel;
		this.sprites = sprites;
		this.particles = particles;
		this.sprite = sprite;
		this.isDynamic = isDynamic;
		this.layers = layers;
		this.transforms = transforms;
		this.keyProperty = IEOBJCallbacks.getModelProperty(this.callback);
	}

	@Override
	public List<BakedQuad> getQuads(
			@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand, @Nonnull ModelData extraData
	)
	{
		if(side!=null)
			return List.of();
		T key;
		if(extraData.has(keyProperty))
			key = extraData.get(keyProperty);
		else
			key = callback.getDefaultKey();
		if(key==null)
			return List.of();
		ShaderCase shader = extraData.get(CapabilityShader.MODEL_PROPERTY);
		return getSpecificModel(key, shader).getQuads();
	}

	@Override
	public List<BakedQuad> getQuads(ModelKey<T> key)
	{
		return modelCache.getUnchecked(key).getQuads();
	}

	@Nullable
	@Override
	public ModelKey<T> getKey(@Nullable BlockState state, @Nonnull RandomSource rand, @Nonnull ModelData extraData)
	{
		T key = extraData.has(keyProperty)?extraData.get(keyProperty): callback.getDefaultKey();
		return new ModelKey<>(key, extraData.get(CapabilityShader.MODEL_PROPERTY));
	}

	public SpecificIEOBJModel<T> getSpecificModel(T key, @Nullable ShaderCase shader)
	{
		return modelCache.getUnchecked(new ModelKey<>(key, shader));
	}

	@Override
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData tileData)
	{
		BlockCallback<T> blockCB = BlockCallback.castOrDefault(callback);
		BlockEntity blockEntity = level.getBlockEntity(pos);
		T key = blockCB.extractKey(level, pos, state, blockEntity);
		ModelData.Builder modelData = tileData.derive();
		modelData.with(keyProperty, key);
		if(blockEntity!=null&&blockEntity.getLevel()!=null)
		{
			ShaderWrapper shaderCap = blockEntity.getLevel().getCapability(
					CapabilityShader.BLOCK, blockEntity.getBlockPos(), null
			);
			if(shaderCap!=null)
				modelData.with(CapabilityShader.MODEL_PROPERTY, shaderCap.getCase());
		}
		return modelData.build();
	}

	public SpecificIEOBJModel<T> getItemModel(ItemStack stack, @Nullable LivingEntity holder)
	{
		GlobalTempData.setActiveHolder(holder);
		T key = ItemCallback.castOrDefault(callback).extractKey(stack, holder);
		CapabilityShader.ShaderWrapper wrapper = stack.getCapability(CapabilityShader.ITEM);
		ShaderCase shader = wrapper==null?null: wrapper.getCase();
		return getSpecificModel(key, shader);
	}

	@Override
	public List<BakedQuad> getItemQuads(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder)
	{
		return getItemModel(stack, holder).getQuads();
	}

	@Override
	public TextureAtlasSprite getParticleIcon()
	{
		return particles;
	}

	/**
	 * @return true if items using this model need IE's custom item renderer (animated groups etc.)
	 */
	public boolean isDynamic()
	{
		return isDynamic;
	}

	@Nullable
	public List<ChunkSectionLayer> getLayers()
	{
		return layers;
	}

	public ItemTransforms getTransforms()
	{
		return transforms;
	}

	public Cache<GroupKey<T>, List<ShadedQuads>> getGroupCache()
	{
		return groupCache;
	}

	public Map<String, Group<OBJMaterial>> getGroups()
	{
		return baseModel.getFacesByGroup();
	}

	public OBJModel<OBJMaterial> getBaseModel()
	{
		return baseModel;
	}

	public ModelState getSprite()
	{
		return sprite;
	}

	public Map<String, TextureAtlasSprite> getSprites()
	{
		return sprites;
	}

	public IEOBJCallback<T> getCallback()
	{
		return callback;
	}

	public record ModelKey<T>(T callbackKey, @Nullable ShaderCase shader)
	{
	}

	public record GroupKey<T>(
			T callbackKey, @Nullable ShaderCase shader, @Nullable ChunkSectionLayer layer, String group
	)
	{
	}
}
