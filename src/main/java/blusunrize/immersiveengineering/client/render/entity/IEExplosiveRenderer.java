/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render.entity;

import net.minecraft.client.renderer.texture.TextureAtlas;
import blusunrize.immersiveengineering.api.client.compat.LegacyEntityRenderer;
import blusunrize.immersiveengineering.common.entities.GunpowderBarrelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import blusunrize.immersiveengineering.client.utils.RenderUtils;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

public class IEExplosiveRenderer extends LegacyEntityRenderer<GunpowderBarrelEntity>
{
	public IEExplosiveRenderer(Context renderManager)
	{
		super(renderManager);
		this.shadowRadius = .5f;
	}

	@Override
	public void render(GunpowderBarrelEntity entity, float entityYaw, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn)
	{
		if(entity.block==null)
			return;
		matrixStackIn.pushPose();
		matrixStackIn.translate(0, 0.5F, 0);
		if(entity.getFuse()-partialTicks+1 < 10)
		{
			float f = 1.0F-((float)entity.getFuse()-partialTicks+1.0F)/10.0F;
			f = Mth.clamp(f, 0.0F, 1.0F);
			f = f*f;
			f = f*f;
			float f1 = 1.0F+f*0.3F;
			matrixStackIn.scale(f1, f1, f1);
		}
		matrixStackIn.mulPose(new Quaternionf().rotateXYZ(0, -Mth.HALF_PI, 0));
		matrixStackIn.translate(-0.5D, -0.5D, 0.5D);
		matrixStackIn.mulPose(new Quaternionf().rotateXYZ(0, Mth.HALF_PI, 0));

		int overlay;
		if(entity.getFuse()/5%2==0)
			overlay = OverlayTexture.pack(OverlayTexture.u(1.0F), 10);
		else
			overlay = OverlayTexture.NO_OVERLAY;
		RenderUtils.renderBlock(entity.block, matrixStackIn, bufferIn, packedLightIn, overlay);

		matrixStackIn.popPose();
	}

	
	public Identifier getTextureLocation(GunpowderBarrelEntity entity)
	{
		return TextureAtlas.LOCATION_BLOCKS;
	}
}