/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.client.utils;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.function.Consumer;

/**
 * 26.1: render types are now a {@link RenderPipeline} plus a {@link RenderSetup}. Most former IE types map onto
 * vanilla pipelines; the custom GLSL shaders (fullbright blocks, points, VBO) are not ported yet.
 * Line render types use the vanilla line pipeline, which needs a per-vertex line width
 * ({@link VertexConsumer#setLineWidth(float)}).
 */
@EventBusSubscriber(modid = ImmersiveEngineering.MODID, value = Dist.CLIENT)
public class IERenderTypes
{
	private static final RenderPipeline TRANSLUCENT_TRIANGLES_PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(ImmersiveEngineering.rl("pipeline/translucent_triangles"))
			.withCull(false)
			.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.build();
	private static final RenderPipeline TRANSLUCENT_NO_DEPTH_PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(ImmersiveEngineering.rl("pipeline/translucent_no_depth"))
			.withCull(false)
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.build();
	private static final RenderPipeline OPAQUE_NO_DEPTH_PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(ImmersiveEngineering.rl("pipeline/opaque_no_depth"))
			.withCull(false)
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.build();

	// 26.1: the block_fullbright shader is gone; block pipelines don't apply directional lighting, so fullbright block
	// quads just need full light coordinates
	public static final RenderType TRANSLUCENT_FULLBRIGHT = RenderTypes.translucentMovingBlock();
	public static final RenderType SOLID_FULLBRIGHT = RenderTypes.solidMovingBlock();
	public static final RenderType LINES = RenderTypes.linesTranslucent();
	public static final RenderType LINES_NONTRANSLUCENT = RenderTypes.lines();
	// 26.1: the rendertype_point shader is gone, nothing in IE draws with this anymore
	public static final RenderType POINTS = RenderTypes.debugQuads();
	public static final RenderType TRANSLUCENT_TRIANGLES = RenderType.create(
			ImmersiveEngineering.MODID+":translucent_triangles", RenderSetup.builder(TRANSLUCENT_TRIANGLES_PIPELINE).createRenderSetup()
	);
	public static final RenderType TRANSLUCENT_POSITION_COLOR = RenderTypes.debugQuads();
	public static final RenderType TRANSLUCENT_NO_DEPTH = RenderType.create(
			ImmersiveEngineering.MODID+":translucent_no_depth", RenderSetup.builder(TRANSLUCENT_NO_DEPTH_PIPELINE).createRenderSetup()
	);
	public static final RenderType CHUNK_MARKER = RenderTypes.lines();
	public static final RenderType POSITION_COLOR_LIGHTMAP = RenderTypes.debugQuads();
	public static final RenderType ITEM_DAMAGE_BAR = RenderType.create(
			ImmersiveEngineering.MODID+":item_damage_bar", RenderSetup.builder(OPAQUE_NO_DEPTH_PIPELINE).createRenderSetup()
	);

	@SubscribeEvent
	public static void registerPipelines(RegisterRenderPipelinesEvent event)
	{
		event.registerPipeline(TRANSLUCENT_TRIANGLES_PIPELINE);
		event.registerPipeline(TRANSLUCENT_NO_DEPTH_PIPELINE);
		event.registerPipeline(OPAQUE_NO_DEPTH_PIPELINE);
	}

	public static RenderType getGui(Identifier texture)
	{
		return RenderTypes.text(texture);
	}

	public static RenderType getLines(float lineWidth)
	{
		return LINES_NONTRANSLUCENT;
	}

	public static RenderType getParticleLines(float lineWidth)
	{
		return LINES;
	}

	public static RenderType getPositionTex(Identifier texture)
	{
		return RenderTypes.text(texture);
	}

	public static RenderType getFullbrightTranslucent(Identifier texture)
	{
		return RenderTypes.entityTranslucentEmissive(texture);
	}

	/**
	 * TODO 26.1: stencil buffers can't be enabled from a render type anymore, this currently doesn't clip anything
	 */
	public static MultiBufferSource wrapWithStencil(MultiBufferSource in, Consumer<VertexConsumer> setupStencilArea, String name, int ref)
	{
		return in;
	}

	/**
	 * TODO 26.1: no way to swap the lightmap texture from a render type anymore
	 */
	public static MultiBufferSource whiteLightmap(MultiBufferSource in)
	{
		return in;
	}
}
