/*
 *  BluSunrize
 *  Copyright (c) 2021
 *
 *  This code is licensed under "Blu's License of Common Sense"
 *  Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.utils;

import java.util.function.IntUnaryOperator;
import net.neoforged.neoforge.client.model.quad.QuadTransforms;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.color.block.BlockTintSource;
import java.util.ArrayList;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.item.BlockItem;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.chickenbones.Matrix4;
import blusunrize.immersiveengineering.mixin.accessors.client.SimpleModelAccess;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import com.mojang.math.Transformation;
import org.joml.Vector3f;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.model.data.ModelData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static blusunrize.immersiveengineering.client.ClientUtils.mc;

public class ModelUtils
{
	public static Transformation fromItemTransform(ItemTransform transform, boolean leftHand)
	{
		Vector3f translate = transform.translation;
		if(leftHand)
		{
			translate = new Vector3f(translate);
			translate.setComponent(0, -translate.x());
		}

		float leftRX = transform.rotation.x();
		float leftRY = transform.rotation.y();
		float leftRZ = transform.rotation.z();
		if(leftHand)
		{
			leftRY = -leftRY;
			leftRZ = -leftRZ;
		}
		Quaternionf leftRotation = new Quaternionf().rotateXYZ(
				Mth.DEG_TO_RAD * leftRX, Mth.DEG_TO_RAD * leftRY, Mth.DEG_TO_RAD * leftRZ
		);

		float rightRX = transform.rightRotation.x();
		float rightRY = transform.rightRotation.y()*(leftHand?-1: 1);
		float rightRZ = transform.rightRotation.z()*(leftHand?-1: 1);
		Quaternionf rightRotation = new Quaternionf().rotateXYZ(
				Mth.DEG_TO_RAD * rightRX, Mth.DEG_TO_RAD * rightRY, Mth.DEG_TO_RAD * rightRZ
		);

		return new Transformation(translate, leftRotation, transform.scale, rightRotation);
	}

	public static Set<BakedQuad> createBakedBox(Vec3 from, Vec3 to, Matrix4 matrix, Direction facing, Function<Direction, TextureAtlasSprite> textureGetter, float[] colour)
	{
		return createBakedBox(from, to, matrix, facing, vertices -> vertices, textureGetter, colour);
	}

	@Nonnull
	public static Set<BakedQuad> createBakedBox(Vec3 from, Vec3 to, Matrix4 matrixIn, Direction facing, Function<Vec3[], Vec3[]> vertexTransformer, Function<Direction, TextureAtlasSprite> textureGetter, float[] colour)
	{
		Transformation matrix = matrixIn.toTransformationMatrix();
		HashSet<BakedQuad> quads = new HashSet<>();
		if(vertexTransformer==null)
			vertexTransformer = v -> v;

		Vec3[] vertices = {
				new Vec3(from.x, from.y, from.z),
				new Vec3(from.x, from.y, to.z),
				new Vec3(to.x, from.y, to.z),
				new Vec3(to.x, from.y, from.z)
		};
		TextureAtlasSprite sprite = textureGetter.apply(Direction.DOWN);
		if(sprite!=null)
			quads.add(createBakedQuad(ClientUtils.applyMatrixToVertices(matrix, vertexTransformer.apply(vertices)), Utils.rotateFacingTowardsDir(Direction.DOWN, facing), sprite, new double[]{from.x*16, 16-from.z*16, to.x*16, 16-to.z*16}, colour, true));

		for(int i = 0; i < vertices.length; i++)
		{
			Vec3 v = vertices[i];
			vertices[i] = new Vec3(v.x, to.y, v.z);
		}
		sprite = textureGetter.apply(Direction.UP);
		if(sprite!=null)
			quads.add(createBakedQuad(ClientUtils.applyMatrixToVertices(matrix, vertexTransformer.apply(vertices)), Utils.rotateFacingTowardsDir(Direction.UP, facing), sprite, new double[]{from.x*16, from.z*16, to.x*16, to.z*16}, colour, false));

		vertices = new Vec3[]{
				new Vec3(to.x, to.y, from.z),
				new Vec3(to.x, from.y, from.z),
				new Vec3(from.x, from.y, from.z),
				new Vec3(from.x, to.y, from.z)
		};
		sprite = textureGetter.apply(Direction.NORTH);
		if(sprite!=null)
			quads.add(createBakedQuad(ClientUtils.applyMatrixToVertices(matrix, vertexTransformer.apply(vertices)), Utils.rotateFacingTowardsDir(Direction.NORTH, facing), sprite, new double[]{from.x*16, 16-to.y*16, to.x*16, 16-from.y*16}, colour, false));

		for(int i = 0; i < vertices.length; i++)
		{
			Vec3 v = vertices[i];
			vertices[i] = new Vec3(v.x, v.y, to.z);
		}
		sprite = textureGetter.apply(Direction.SOUTH);
		if(sprite!=null)
			quads.add(createBakedQuad(ClientUtils.applyMatrixToVertices(matrix, vertexTransformer.apply(vertices)), Utils.rotateFacingTowardsDir(Direction.SOUTH, facing), sprite, new double[]{to.x*16, 16-to.y*16, from.x*16, 16-from.y*16}, colour, true));

		vertices = new Vec3[]{
				new Vec3(from.x, to.y, to.z),
				new Vec3(from.x, from.y, to.z),
				new Vec3(from.x, from.y, from.z),
				new Vec3(from.x, to.y, from.z)
		};
		sprite = textureGetter.apply(Direction.WEST);
		if(sprite!=null)
			quads.add(createBakedQuad(ClientUtils.applyMatrixToVertices(matrix, vertexTransformer.apply(vertices)), Utils.rotateFacingTowardsDir(Direction.WEST, facing), sprite, new double[]{to.z*16, 16-to.y*16, from.z*16, 16-from.y*16}, colour, true));

		for(int i = 0; i < vertices.length; i++)
		{
			Vec3 v = vertices[i];
			vertices[i] = new Vec3(to.x, v.y, v.z);
		}
		sprite = textureGetter.apply(Direction.EAST);
		if(sprite!=null)
			quads.add(createBakedQuad(ClientUtils.applyMatrixToVertices(matrix, vertexTransformer.apply(vertices)), Utils.rotateFacingTowardsDir(Direction.EAST, facing), sprite, new double[]{16-to.z*16, 16-to.y*16, 16-from.z*16, 16-from.y*16}, colour, false));

		return quads;
	}

	public static BakedQuad createBakedQuad(Vec3[] vertices, Direction facing, TextureAtlasSprite sprite, double[] uvs, float[] colour, boolean invert)
	{
		BakedQuadBuilder builder = new BakedQuadBuilder();
		Vec3i normalInt = facing.getUnitVec3i();
		Vec3 faceNormal = new Vec3(normalInt.getX(), normalInt.getY(), normalInt.getZ());
		int vId = invert?3: 0;
		int u = vId > 1?2: 0;
		builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[1], sprite, colour, 1);
		vId = invert?2: 1;
		u = vId > 1?2: 0;
		builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[3], sprite, colour, 1);
		vId = invert?1: 2;
		u = vId > 1?2: 0;
		builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[3], sprite, colour, 1);
		vId = invert?0: 3;
		u = vId > 1?2: 0;
		builder.putVertexData(vertices[vId], faceNormal, uvs[u], uvs[1], sprite, colour, 1);
		return builder.bake(-1, facing, sprite, true);
	}

	@Nullable
	public static Identifier getSideTexture(@Nonnull ItemStack stack, Direction side)
	{
		// 26.1: TODO non-block items (item models are no longer simple quad lists)
		if(stack.getItem() instanceof BlockItem blockItem)
			return getSideTexture(blockItem.getBlock().defaultBlockState(), side);
		return null;
	}

	@Nullable
	public static Identifier getSideTexture(@Nonnull BlockState state, Direction side)
	{
		BlockStateModel model = mc().getModelManager().getBlockStateModelSet().get(state);
		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(ApiUtils.RANDOM_SOURCE, parts);
		for(Direction d : new Direction[]{side, null})
			for(BlockStateModelPart part : parts)
			{
				List<BakedQuad> quads = part.getQuads(d);
				if(!quads.isEmpty())
					return quads.get(0).materialInfo().sprite().contents().name();
			}
		return null;
	}

	public static BakedQuad reverseOrder(BakedQuad in)
	{
		MutableQuad quad = new MutableQuad().setFrom(in);
		MutableQuad reversed = new MutableQuad().setFrom(in);
		for(int i = 0; i < 4; ++i)
		{
			reversed.setPosition(3-i, quad.x(i), quad.y(i), quad.z(i));
			reversed.setPackedUv(3-i, quad.packedUv(i));
			reversed.setColor(3-i, quad.color(i));
			reversed.setNormal(3-i, quad.normalX(i), quad.normalY(i), quad.normalZ(i));
		}
		return reversed.toBakedQuad();
	}

	/**
	 * @return the quads of the block state model for the given state, from all model parts
	 */
	public static List<BakedQuad> getBlockQuads(BlockState state, @Nullable Direction side, RandomSource random)
	{
		BlockStateModel model = mc().getModelManager().getBlockStateModelSet().get(state);
		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(random, parts);
		List<BakedQuad> quads = new ArrayList<>();
		for(BlockStateModelPart part : parts)
			quads.addAll(part.getQuads(side));
		return quads;
	}

	public static TextureAtlasSprite getParticleSprite(BlockState state)
	{
		return mc().getModelManager().getBlockStateModelSet().get(state).particleMaterial().sprite();
	}

	/**
	 * @return the ARGB tint of the given tint layer of a block, -1 if untinted
	 */
	public static int getBlockTint(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex)
	{
		BlockTintSource source = mc().getBlockColors().getTintSource(state, tintIndex);
		if(source==null)
			return -1;
		if(level!=null&&pos!=null)
			return source.colorInWorld(state, level, pos);
		return source.color(state);
	}

	/**
	 * Bakes the tint of tinted quads into the vertex colors
	 */
	public static List<BakedQuad> applyTint(List<BakedQuad> quads, IntUnaryOperator tintForIndex)
	{
		List<BakedQuad> result = new ArrayList<>(quads.size());
		for(BakedQuad quad : quads)
		{
			int tintIndex = quad.materialInfo().tintIndex();
			if(tintIndex < 0)
			{
				result.add(quad);
				continue;
			}
			int tint = tintForIndex.applyAsInt(tintIndex);
			MutableQuad mutable = new MutableQuad().setFrom(quad);
			for(int i = 0; i < 4; ++i)
				mutable.setColor(i, ARGB.multiply(mutable.color(i), tint|0xff000000));
			mutable.setTintIndex(-1);
			result.add(mutable.toBakedQuad());
		}
		return result;
	}

	public static List<BakedQuad> transform(List<BakedQuad> quads, Transformation transform)
	{
		List<BakedQuad> result = new ArrayList<>(quads.size());
		for(BakedQuad quad : quads)
			result.add(QuadTransforms.applyTransformation(quad, transform));
		return result;
	}
}
