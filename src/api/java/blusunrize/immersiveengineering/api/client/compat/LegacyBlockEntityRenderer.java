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
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Lets pre-1.21.9 style block entity renderers (rendering directly into a MultiBufferSource) run on the render state
 * + submit pipeline. New renderers should implement {@link BlockEntityRenderer} directly instead.
 */
public interface LegacyBlockEntityRenderer<T extends BlockEntity>
		extends BlockEntityRenderer<T, LegacyBlockEntityRenderer.LegacyState<T>>
{
	void render(T blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffers, int light, int overlay);

	@Override
	default LegacyState<T> createRenderState()
	{
		return new LegacyState<>();
	}

	@Override
	default void extractRenderState(
			T blockEntity, LegacyState<T> state, float partialTicks, Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
	)
	{
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.blockEntity = blockEntity;
		state.partialTicks = partialTicks;
	}

	@Override
	default void submit(LegacyState<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
	{
		if(state.blockEntity==null)
			return;
		RecordingBufferSource buffers = new RecordingBufferSource();
		render(state.blockEntity, state.partialTicks, new PoseStack(), buffers, state.lightCoords, OverlayTexture.NO_OVERLAY);
		buffers.submitTo(poseStack, collector);
	}

	class LegacyState<T extends BlockEntity> extends BlockEntityRenderState
	{
		@Nullable
		public T blockEntity;
		public float partialTicks;
	}
}
