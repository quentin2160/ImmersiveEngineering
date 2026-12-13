/*
 * BluSunrize
 * Copyright (c) 2025
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.compat.jei;

import org.joml.Matrix3x2fStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Heavily inspired by Create, which is published under MIT license.
 * Thanks folks!
 */
public record DoubleIcon(IDrawable main, IDrawable secondary, float scale) implements IDrawable
{
	@Override
	public int getWidth()
	{
		return 18;
	}

	@Override
	public int getHeight()
	{
		return 18;
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics, int xOffset, int yOffset)
	{
		Matrix3x2fStack matrixStack = graphics.pose();

		matrixStack.pushMatrix();
		matrixStack.translate(xOffset, yOffset);
		main.draw(graphics, 1, 1);

		matrixStack.pushMatrix();
		matrixStack.translate(18-scale*secondary.getWidth(), 18-scale*secondary.getHeight());
		matrixStack.scale(scale, scale);
		secondary.draw(graphics, 0, 0);
		matrixStack.popMatrix();

		matrixStack.popMatrix();
	}

}
