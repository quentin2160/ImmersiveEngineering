/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.client.utils;

import blusunrize.immersiveengineering.api.client.utils.QuadRenderCompat;
import blusunrize.immersiveengineering.api.client.IVertexBufferHolder;
import blusunrize.immersiveengineering.api.utils.ResettableLazy;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;

import java.util.List;
import java.util.function.Supplier;

/**
 * 26.1: the GL VBO path (custom shader + VertexBuffer) no longer exists in the new rendering backend, everything is
 * rendered through the regular buffer source now. TODO: reintroduce caching via GpuBuffers if needed for performance
 */
public class VertexBufferHolder implements IVertexBufferHolder
{
	private final Renderer renderer;

	private static VertexBufferHolder forQuads(Supplier<List<BakedQuad>> quads)
	{
		final ResettableLazy<List<BakedQuad>> cachedQuads = new ResettableLazy<>(quads);
		return new VertexBufferHolder(new Renderer()
		{
			@Override
			public void render(VertexConsumer builder, PoseStack transform, int light, int overlay)
			{
				for(BakedQuad quad : cachedQuads.get())
					QuadRenderCompat.putQuad(builder, transform.last(), quad, 1, 1, 1, 1, light, overlay);
			}

			@Override
			public void reset()
			{
				cachedQuads.reset();
			}
		});
	}

	private VertexBufferHolder(Renderer renderer)
	{
		this.renderer = renderer;
	}

	public static void addToAPI()
	{
		IVertexBufferHolder.CREATE.setValue(new VertexBufferHolderFactory()
		{
			@Override
			public IVertexBufferHolder create(Renderer renderer)
			{
				return new VertexBufferHolder(renderer);
			}

			@Override
			public IVertexBufferHolder apply(Supplier<List<BakedQuad>> quads)
			{
				return forQuads(quads);
			}
		});
	}

	@Override
	public void render(RenderType type, int light, int overlay, MultiBufferSource directOut, PoseStack transform, boolean inverted)
	{
		VertexConsumer builder = directOut.getBuffer(type);
		if(inverted)
			builder = new InvertingVertexBuffer(4, builder);
		renderer.render(builder, transform, light, overlay);
	}

	@Override
	public void reset()
	{
		renderer.reset();
	}
}
