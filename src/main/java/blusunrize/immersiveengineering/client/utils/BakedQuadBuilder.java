/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.utils;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.quad.MutableQuad;

import javax.annotation.Nullable;

/**
 * 26.1: builds quads through NeoForge's {@link MutableQuad} instead of raw vertex data
 */
public class BakedQuadBuilder
{
	private final MutableQuad quad = new MutableQuad();
	private int nextVertex = 0;
	private boolean hasTranslucentColor = false;

	public void putVertexData(
			Vec3 pos, Vec3 faceNormal, double u, double v, TextureAtlasSprite sprite, float[] colour, float alpha
	)
	{
		// TODO pass un-16-nification further up in the logic
		putVertexData(pos, faceNormal, sprite.getU((float)(u/16)), sprite.getV((float)(v/16)), colour, alpha);
	}

	public void putVertexData(Vec3 pos, Vec3 faceNormal, double u, double v, float[] colour, float alpha)
	{
		int vertex = nextVertex++;
		quad.setPosition(vertex, (float)pos.x, (float)pos.y, (float)pos.z);
		quad.setUv(vertex, (float)u, (float)v);
		quad.setNormal(vertex, (float)faceNormal.x, (float)faceNormal.y, (float)faceNormal.z);
		float a = colour[3]*alpha;
		if(a < 1)
			hasTranslucentColor = true;
		quad.setColor(vertex, ARGB.colorFromFloat(a, colour[0], colour[1], colour[2]));
	}

	public BakedQuad bake(int tint, Direction side, TextureAtlasSprite texture, boolean shade)
	{
		return bake(tint, side, texture, shade, null, null);
	}

	public BakedQuad bake(
			int tint, Direction side, TextureAtlasSprite texture, boolean shade,
			@Nullable ChunkSectionLayer layer, @Nullable RenderType itemType
	)
	{
		boolean translucent = hasTranslucentColor||texture.transparency().hasTranslucent();
		if(layer==null)
			layer = hasTranslucentColor?ChunkSectionLayer.TRANSLUCENT: ChunkSectionLayer.byTransparency(texture.transparency());
		if(itemType==null)
			itemType = defaultItemType(texture, translucent);
		quad.setTintIndex(tint);
		quad.setDirection(side);
		quad.setShade(shade);
		quad.setSprite(texture, layer, itemType);
		return quad.toBakedQuad();
	}

	public static RenderType defaultItemType(TextureAtlasSprite texture, boolean translucent)
	{
		if(texture.atlasLocation().equals(TextureAtlas.LOCATION_BLOCKS))
			return translucent?Sheets.translucentBlockItemSheet(): Sheets.cutoutBlockItemSheet();
		else
			return translucent?Sheets.translucentItemSheet(): Sheets.cutoutItemSheet();
	}
}
