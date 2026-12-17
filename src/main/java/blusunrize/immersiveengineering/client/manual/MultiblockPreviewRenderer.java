/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.manual;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * Renders the 3D multiblock preview of the manual into an offscreen texture, since GUI poses are 2D in 26.1
 */
public class MultiblockPreviewRenderer extends PictureInPictureRenderer<MultiblockPreviewRenderer.State>
{
	public MultiblockPreviewRenderer(MultiBufferSource.BufferSource bufferSource)
	{
		super(bufferSource);
	}

	@Override
	public Class<State> getRenderStateClass()
	{
		return State.class;
	}

	@Override
	protected void renderToTexture(State state, PoseStack poseStack)
	{
		Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
		// PiP origin is the bottom-center of the texture (y down, like the GUI) and z is flipped compared to the GUI;
		// move to GUI-like coordinates relative to x0/y0
		poseStack.scale(1, 1, -1);
		poseStack.translate(-(state.x1()-state.x0())/2f, -(state.y1()-state.y0()), 0);
		state.renderer().accept(poseStack, bufferSource);
	}

	@Override
	public boolean canBeReusedFor(State state, int textureWidth, int textureHeight)
	{
		return false;
	}

	@Override
	protected boolean textureIsReadyToBlit(State renderState)
	{
		return false;
	}

	@Override
	protected String getTextureLabel()
	{
		return "ie_multiblock_preview";
	}

	public record State(
			int x0, int y0, int x1, int y1,
			@Nullable ScreenRectangle scissorArea,
			@Nullable ScreenRectangle bounds,
			BiConsumer<PoseStack, MultiBufferSource> renderer
	) implements PictureInPictureRenderState
	{
		public State(int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissor, BiConsumer<PoseStack, MultiBufferSource> renderer)
		{
			this(x0, y0, x1, y1, scissor, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissor), renderer);
		}

		@Override
		public float scale()
		{
			return 1;
		}
	}
}
