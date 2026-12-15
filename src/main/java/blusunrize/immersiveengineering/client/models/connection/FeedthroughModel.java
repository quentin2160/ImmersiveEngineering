/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models.connection;

import blusunrize.immersiveengineering.api.IEProperties;
import blusunrize.immersiveengineering.api.client.ICacheKeyProvider;
import blusunrize.immersiveengineering.api.utils.DirectionUtils;
import blusunrize.immersiveengineering.api.wires.WireApi;
import blusunrize.immersiveengineering.api.wires.WireApi.FeedthroughModelInfo;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.utils.ModelUtils;
import blusunrize.immersiveengineering.common.blocks.metal.FeedthroughBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.FeedthroughBlockEntity.FeedthroughData;
import blusunrize.immersiveengineering.common.blocks.metal.FeedthroughBlockEntity.ItemData;
import blusunrize.immersiveengineering.common.register.IEDataComponents;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Transformation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelData.Builder;
import net.neoforged.neoforge.model.data.ModelProperty;
import org.joml.Vector3f;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.IntUnaryOperator;

import static blusunrize.immersiveengineering.api.wires.WireApi.INFOS;
import static net.minecraft.core.Direction.Axis.Y;

public class FeedthroughModel extends BakedIEModel implements ICacheKeyProvider<Pair<FeedthroughModel.FeedthroughCacheKey, Direction>>
{
	public static final LoadingCache<FeedthroughCacheKey, SpecificFeedthroughModel> CACHE = CacheBuilder.newBuilder()
			.expireAfterAccess(2, TimeUnit.MINUTES)
			.maximumSize(100)
			.build(CacheLoader.from(key -> new SpecificFeedthroughModel(key, i -> key.defaultColorMultipliers)));
	private static final Cache<ItemStack, SpecificFeedthroughModel> ITEM_MODEL_CACHE = CacheBuilder.newBuilder()
			.maximumSize(100)
			.expireAfterAccess(60, TimeUnit.SECONDS)
			.build();
	private static final ModelProperty<FeedthroughData> FEEDTHROUGH = new ModelProperty<>();

	@Override
	public List<BakedQuad> getQuads(Pair<FeedthroughCacheKey, Direction> key)
	{
		return CACHE.getUnchecked(key.getFirst()).getQuads(null, key.getSecond(), RandomSource.create());
	}

	@Override
	public ModelData getModelData(BlockAndTintGetter world, BlockPos pos, BlockState state, ModelData tileData)
	{
		Builder fullData = tileData.derive();
		BlockEntity te = world.getBlockEntity(pos);
		if(te instanceof FeedthroughBlockEntity feedthrough)
		{
			int color = ModelUtils.getBlockTint(feedthrough.stateForMiddle, world, pos, 0);
			FeedthroughData d = new FeedthroughData(
					feedthrough.stateForMiddle,
					feedthrough.reference,
					state.getValue(IEProperties.FACING_ALL),
					feedthrough.offset,
					color
			);
			fullData.with(FEEDTHROUGH, d);
		}
		return fullData.build();
	}

	@Override
	public TextureAtlasSprite getParticleIcon()
	{
		return ModelUtils.getParticleSprite(Blocks.STONE.defaultBlockState());
	}

	// TODO move to JSON
	private static final ItemTransforms transform = new ItemTransforms(
			new ItemTransform(new Vector3f(75, 45, 0), new Vector3f(0, 0, 0), new Vector3f(.375F, .375F, .375F)),//3Left
			new ItemTransform(new Vector3f(75, 45, 0), new Vector3f(0, 0, 0), new Vector3f(.375F, .375F, .375F)),//3Right
			new ItemTransform(new Vector3f(0, 225, 0), new Vector3f(0, 0, 0), new Vector3f(.4F, .4F, .4F)),//1Left
			new ItemTransform(new Vector3f(0, 45, 0), new Vector3f(0, 0, 0), new Vector3f(.4F, .4F, .4F)),//1Right
			new ItemTransform(new Vector3f(), new Vector3f(), new Vector3f()),//Head?
			new ItemTransform(new Vector3f(30, 225, 0), new Vector3f(0, 0, 0), new Vector3f(.6F, .6F, .6F)),//GUI
			new ItemTransform(new Vector3f(), new Vector3f(0, .3F, 0), new Vector3f(.25F, .25F, .25F)),//Ground
			new ItemTransform(new Vector3f(0, 180, 45), new Vector3f(0, 0, -.1875F), new Vector3f(.5F, .5F, .5F)), ItemTransform.NO_TRANSFORM);

	@Override
	public ItemTransforms getTransforms()
	{
		return transform;
	}

	@Nullable
	@Override
	public Pair<FeedthroughCacheKey, Direction> getKey(@Nullable BlockState state, @Nonnull RandomSource rand, @Nonnull ModelData extraData)
	{
		BlockState baseState = Blocks.STONE.defaultBlockState();
		WireType wire = WireType.COPPER;
		Direction facing = Direction.NORTH;
		int offset = 1;
		int colorMultiplier = 0xffffffff;

		if(extraData.has(FEEDTHROUGH))
		{
			FeedthroughData data = extraData.get(FEEDTHROUGH);
			assert (data!=null);
			baseState = data.baseState();
			wire = data.wire();
			facing = data.facing();
			offset = data.offset();
			colorMultiplier = data.colorMultiplier();
		}
		return Pair.of(new FeedthroughCacheKey(wire, baseState, offset, facing, colorMultiplier), null);
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand, @Nonnull ModelData extraData)
	{
		Pair<FeedthroughCacheKey, Direction> key = getKey(state, rand, extraData);
		if(key==null)
			return List.of();
		return CACHE.getUnchecked(key.getFirst()).getQuads(null, side, rand);
	}

	@Override
	public List<BakedQuad> getItemQuads(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder)
	{
		try
		{
			return ITEM_MODEL_CACHE.get(stack, () -> new SpecificFeedthroughModel(stack))
					.getQuads(null, null, RandomSource.create());
		} catch(ExecutionException e)
		{
			throw new RuntimeException(e);
		}
	}

	public static class FeedthroughCacheKey
	{
		final WireType type;
		final BlockState baseState;
		final int offset;
		final Direction facing;
		final int defaultColorMultipliers;

		public FeedthroughCacheKey(WireType type, BlockState baseState, int offset, Direction facing)
		{
			this(type, baseState, offset, facing, -1);
		}

		public FeedthroughCacheKey(WireType type, BlockState baseState, int offset, Direction facing, int colorMultiplier)
		{
			this.type = type;
			this.baseState = baseState;
			this.offset = offset;
			this.facing = facing;
			this.defaultColorMultipliers = colorMultiplier;
		}

		@Override
		public boolean equals(Object o)
		{
			if(this==o) return true;
			if(o==null||getClass()!=o.getClass()) return false;
			FeedthroughCacheKey that = (FeedthroughCacheKey)o;
			return offset==that.offset&&
					defaultColorMultipliers==that.defaultColorMultipliers&&
					type.equals(that.type)&&
					baseState.equals(that.baseState)&&
					facing==that.facing;
		}

		@Override
		public int hashCode()
		{
			return Objects.hash(type, baseState, offset, facing, defaultColorMultipliers);
		}
	}

	private static class SpecificFeedthroughModel
	{
		private static final float[] WHITE = {1, 1, 1, 1};
		private static final Vec3[] vertices = {
				new Vec3(.75F, .001F, .75F), new Vec3(.75F, .001F, .25F),
				new Vec3(.25F, .001F, .25F), new Vec3(.25F, .001F, .75F)
		};
		List<List<BakedQuad>> quads = new ArrayList<>(7);

		public SpecificFeedthroughModel(ItemStack stack)
		{
			final var itemData = stack.getOrDefault(IEDataComponents.FEEDTHROUGH_DATA, ItemData.FALLBACK);
			BlockState state = itemData.middleState();
			if(state.getBlock()==Blocks.AIR)
				state = Blocks.BOOKSHELF.defaultBlockState();
			final BlockState middle = state;
			init(new FeedthroughCacheKey(itemData.type(), state, Integer.MAX_VALUE, Direction.NORTH),
					i -> ModelUtils.getBlockTint(middle, null, null, i));
		}

		public SpecificFeedthroughModel(FeedthroughCacheKey key, IntUnaryOperator colorMultiplier)
		{
			init(key, colorMultiplier);
		}

		private void init(FeedthroughCacheKey k, IntUnaryOperator colorMultiplier)
		{
			RandomSource random = RandomSource.create(0);
			for(int j = 0; j < 7; j++)
			{
				Direction side = j < 6?DirectionUtils.VALUES[j]: null;
				Direction facing = k.facing;
				switch(k.offset)
				{
					case 0:
						quads.add(ModelUtils.applyTint(ModelUtils.getBlockQuads(k.baseState, side, random), colorMultiplier));
						break;
					case 1:
						facing = facing.getOpposite();
					case -1:
						quads.add(getConnQuads(facing, side, k.type, new Matrix4(), random));
						break;
					case Integer.MAX_VALUE:
						Matrix4 mat = new Matrix4();
						mat.translate(0, 0, 1);
						List<BakedQuad> all = new ArrayList<>(getConnQuads(facing, side, k.type, mat, random));
						mat = new Matrix4();
						mat.translate(0, 0, -1);
						all.addAll(getConnQuads(facing.getOpposite(), side, k.type, mat, random));
						all.addAll(ModelUtils.applyTint(ModelUtils.getBlockQuads(k.baseState, side, random), colorMultiplier));
						quads.add(all);
						break;
				}
				if(quads.size() <= j)
					quads.add(ImmutableList.of());
			}
		}

		private List<BakedQuad> getConnQuads(Direction facing, Direction side, WireType type, Matrix4 mat, RandomSource source)
		{
			//connector model+feedthrough border
			WireApi.FeedthroughModelInfo info = INFOS.get(type);
			mat.translate(.5, .5, .5);
			if(facing.getAxis()==Y)
			{
				if(facing==Direction.UP)
					mat.rotate(Math.PI, 1, 0, 0);
			}
			else
			{
				Direction rotateAround = DirectionUtils.rotateAround(facing, Y);
				mat.rotate(Math.PI/2, rotateAround.getStepX(), rotateAround.getStepY(),
						rotateAround.getStepZ());
			}
			mat.translate(-.5, -.5, -.5);
			List<BakedQuad> conn = new ArrayList<>(ModelUtils.getBlockQuads(
					info.connector().setValue(IEProperties.FACING_ALL, Direction.DOWN), side, source
			));
			if(side==facing)
				conn.add(ModelUtils.createBakedQuad(
						vertices, Direction.UP, getTexture(info), info.uvs(), WHITE, false
				));
			return ModelUtils.transform(conn, new Transformation(mat.toMatrix4f()));
		}

		private static TextureAtlasSprite getTexture(FeedthroughModelInfo info)
		{
			return ClientUtils.getSprite(info.texture());
		}

		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand)
		{
			return quads.get(side==null?6: side.get3DDataValue());
		}
	}
}
