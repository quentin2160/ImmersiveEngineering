/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.client.models.split;

import blusunrize.immersiveengineering.api.utils.Color4;
import blusunrize.immersiveengineering.client.utils.BakedQuadBuilder;
import com.google.common.base.Preconditions;
import com.mojang.math.Transformation;
import malte0811.modelsplitter.math.Vec3d;
import malte0811.modelsplitter.model.Polygon;
import malte0811.modelsplitter.model.UVCoords;
import malte0811.modelsplitter.model.Vertex;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import org.joml.Vector3f;
import org.joml.Vector4f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class PolygonUtils
{
	public static Polygon<ExtraQuadData> toPolygon(BakedQuad quad)
	{
		List<Vertex> vertices = new ArrayList<>(4);
		MutableQuad mutable = new MutableQuad().setFrom(quad);
		final int color = mutable.color(0);
		Vector3f faceNormal = quad.direction().getUnitVec3f().get(new Vector3f());
		for(int v = 0; v < 4; ++v)
		{
			int packedNormal = mutable.packedNormal(v);
			Vector3f normal = BakedNormals.isUnspecified(packedNormal)?faceNormal: BakedNormals.unpack(packedNormal, null);
			final Vec3d normalVec = new Vec3d(normal.x(), normal.y(), normal.z()).normalize();
			final UVCoords uv = new UVCoords(mutable.u(v), mutable.v(v));
			final Vec3d pos = new Vec3d(mutable.x(v), mutable.y(v), mutable.z(v));
			vertices.add(new Vertex(pos, normalVec, uv));
			Preconditions.checkState(mutable.color(v)==color, "All vertices in a quad must have the same color, otherwise we need changes in BMS");
		}
		return new Polygon<>(vertices, new ExtraQuadData(
				quad.materialInfo().sprite(),
				new Color4(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color)),
				quad.materialInfo().layer(), quad.materialInfo().itemRenderType()
		));
	}

	public static BakedQuad toBakedQuad(Polygon<ExtraQuadData> poly, ModelState transform)
	{
		return toBakedQuad(poly.getPoints(), poly.getTexture(), transform.transformation().blockCenterToCorner(), true, true);
	}

	public static BakedQuad toBakedQuad(List<Vertex> points, ExtraQuadData data, Transformation rotation, boolean absoluteUV, boolean shade)
	{
		Preconditions.checkArgument(points.size()==4);
		BakedQuadBuilder quadBuilder = new BakedQuadBuilder();
		Vector3f normal = new Vector3f();
		for(Vertex v : points)
		{
			Vector4f pos = new Vector4f();
			pos.set(toArray(v.position(), 4));
			normal.set(toArray(v.normal(), 3));
			rotation.transformPosition(pos);
			rotation.transformNormal(normal);
			pos.mul(1/pos.w);
			final double epsilon = 1e-5;
			for(int i = 0; i < 2; ++i)
			{
				if(Math.abs(i-pos.x()) < epsilon) pos.setComponent(0, i);
				if(Math.abs(i-pos.y()) < epsilon) pos.setComponent(1, i);
				if(Math.abs(i-pos.z()) < epsilon) pos.setComponent(2, i);
			}
			quadBuilder.putVertexData(
					new Vec3(pos.x(), pos.y(), pos.z()),
					new Vec3(normal),
					absoluteUV?v.uv().u(): data.sprite().getU((float)v.uv().u()),
					absoluteUV?v.uv().v(): data.sprite().getV((float)(1-v.uv().v())),
					new float[]{data.color.r(), data.color.g(), data.color.b(), data.color.a()},
					1
			);
		}
		return quadBuilder.bake(
				-1, Direction.getApproximateNearest(normal.x(), normal.y(), normal.z()), data.sprite(), shade,
				data.layer(), data.itemRenderType()
		);
	}

	private static float[] toArray(Vec3d vec, int length)
	{
		float[] ret = new float[length];
		for(int i = 0; i < 3; ++i)
			ret[i] = (float)vec.get(i);
		for(int i = 3; i < length; ++i)
			ret[i] = 1;
		return ret;
	}

	/**
	 * @param layer          the chunk layer to use for the quad, null to derive it from the sprite and color
	 * @param itemRenderType the item render type to use for the quad, null to derive it from the sprite and color
	 */
	public record ExtraQuadData(
			TextureAtlasSprite sprite, Color4 color,
			@Nullable ChunkSectionLayer layer, @Nullable RenderType itemRenderType
	)
	{
		public ExtraQuadData(TextureAtlasSprite sprite, Color4 color)
		{
			this(sprite, color, null, null);
		}
	}
}
