/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/**
 * Lets pre-1.21.9 style entity renderers (rendering directly into a MultiBufferSource) run on the render state +
 * submit pipeline. New renderers should extend {@link EntityRenderer} directly instead.
 */
public abstract class LegacyEntityRenderer<T extends Entity> extends EntityRenderer<T, LegacyEntityRenderer.LegacyState<T>>
{
	protected LegacyEntityRenderer(EntityRendererProvider.Context context)
	{
		super(context);
	}

	public abstract void render(
			T entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffers, int light
	);

	@Override
	public LegacyState<T> createRenderState()
	{
		return new LegacyState<>();
	}

	@Override
	public void extractRenderState(T entity, LegacyState<T> state, float partialTicks)
	{
		super.extractRenderState(entity, state, partialTicks);
		state.entity = entity;
		state.yaw = entity.getYRot(partialTicks);
	}

	@Override
	public void submit(LegacyState<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
	{
		super.submit(state, poseStack, collector, camera);
		if(state.entity==null)
			return;
		RecordingBufferSource buffers = new RecordingBufferSource();
		render(state.entity, state.yaw, state.partialTick, new PoseStack(), buffers, state.lightCoords);
		buffers.submitTo(poseStack, collector);
	}

	public static class LegacyState<T extends Entity> extends EntityRenderState
	{
		@Nullable
		public T entity;
		public float yaw;
	}
}
