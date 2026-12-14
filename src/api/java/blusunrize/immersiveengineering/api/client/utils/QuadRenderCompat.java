/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api.client.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;

/**
 * 26.1 replacement for the removed VertexConsumer#putBulkData(pose, quad, r, g, b, a, light, overlay)
 */
public final class QuadRenderCompat
{
	private QuadRenderCompat()
	{
	}

	public static void putQuad(
			VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad,
			float red, float green, float blue, float alpha, int light, int overlay
	)
	{
		QuadInstance instance = new QuadInstance();
		instance.setColor(ARGB.colorFromFloat(alpha, red, green, blue));
		instance.setLightCoords(light);
		instance.setOverlayCoords(overlay);
		consumer.putBakedQuad(pose, quad, instance);
	}
}
