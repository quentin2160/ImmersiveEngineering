/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.utils;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 26.1: GUIs can no longer write into vertex buffers directly. This records arbitrary 2D quads and submits them as a
 * custom GUI element.
 */
public final class GuiDrawing
{
	private GuiDrawing()
	{
	}

	public interface QuadSink
	{
		/**
		 * Adds one vertex, four consecutive vertices form a quad
		 */
		void vertex(float x, float y, float u, float v, int argb);

		default void vertex(float x, float y, int argb)
		{
			vertex(x, y, 0, 0, argb);
		}
	}

	public static void colouredQuads(GuiGraphicsExtractor graphics, Consumer<QuadSink> draw)
	{
		submit(graphics, RenderPipelines.GUI, TextureSetup.noTexture(), draw);
	}

	public static void texturedQuads(GuiGraphicsExtractor graphics, Identifier texture, Consumer<QuadSink> draw)
	{
		AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(texture);
		submit(graphics, RenderPipelines.GUI_TEXTURED, TextureSetup.singleTexture(tex.getTextureView(), tex.getSampler()), draw);
	}

	public static void submit(GuiGraphicsExtractor graphics, RenderPipeline pipeline, TextureSetup textures, Consumer<QuadSink> draw)
	{
		FloatArrayList data = new FloatArrayList();
		IntArrayList colors = new IntArrayList();
		draw.accept((x, y, u, v, argb) -> {
			data.add(x);
			data.add(y);
			data.add(u);
			data.add(v);
			colors.add(argb);
		});
		if(colors.isEmpty())
			return;
		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
		for(int i = 0; i < colors.size(); ++i)
		{
			minX = Math.min(minX, data.getFloat(4*i));
			maxX = Math.max(maxX, data.getFloat(4*i));
			minY = Math.min(minY, data.getFloat(4*i+1));
			maxY = Math.max(maxY, data.getFloat(4*i+1));
		}
		ScreenRectangle scissor = graphics.peekScissorStack();
		ScreenRectangle bounds = new ScreenRectangle(
				(int)Math.floor(minX), (int)Math.floor(minY),
				(int)Math.ceil(maxX-minX)+1, (int)Math.ceil(maxY-minY)+1
		).transformMaxBounds(pose);
		if(scissor!=null)
			bounds = scissor.intersection(bounds);
		graphics.submitGuiElementRenderState(new QuadsState(
				pipeline, textures, pose, data.toFloatArray(), colors.toIntArray(), scissor, bounds
		));
	}

	private record QuadsState(
			RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, float[] data, int[] colors,
			@Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds
	) implements GuiElementRenderState
	{
		@Override
		public void buildVertices(VertexConsumer consumer)
		{
			for(int i = 0; i < colors.length; ++i)
				consumer.addVertexWith2DPose(pose, data[4*i], data[4*i+1])
						.setUv(data[4*i+2], data[4*i+3])
						.setColor(colors[i]);
		}
	}
}
