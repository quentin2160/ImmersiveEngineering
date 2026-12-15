/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render.tile;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.client.render.IEShaderLayerCompositeTexture;
import blusunrize.immersiveengineering.common.blocks.cloth.ShaderBannerBlockEntity;
import blusunrize.immersiveengineering.common.blocks.cloth.ShaderBannerStandingBlock;
import blusunrize.immersiveengineering.common.blocks.cloth.ShaderBannerWallBlock;
import blusunrize.immersiveengineering.common.register.IEBlocks.Cloth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import javax.annotation.Nullable;
import java.util.HashMap;

public class ShaderBannerRenderer extends IEBlockEntityRenderer<ShaderBannerBlockEntity>
{
	private final ModelPart standingModel;
	private final ModelPart wallModel;
	private final ModelPart standingFlag;
	private final ModelPart wallFlag;

	public ShaderBannerRenderer(BlockEntityRendererProvider.Context ctx)
	{
		this.standingModel = ctx.bakeLayer(ModelLayers.STANDING_BANNER);
		this.wallModel = ctx.bakeLayer(ModelLayers.WALL_BANNER);
		this.standingFlag = ctx.bakeLayer(ModelLayers.STANDING_BANNER_FLAG);
		this.wallFlag = ctx.bakeLayer(ModelLayers.WALL_BANNER_FLAG);
	}

	@Override
	public void render(ShaderBannerBlockEntity te, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn)
	{
		Identifier resourcelocation = this.getBannerResourceLocation(te);
		if(resourcelocation==null)
			return;
		long time = te.getLevelNonnull().getGameTime();
		float angle;
		ModelPart body;
		ModelPart flagRoot;
		if(te.getState().getBlock()==Cloth.SHADER_BANNER.get())
		{
			// Standing banner, we have 16 different rotations.
			angle = te.getState().getValue(ShaderBannerStandingBlock.ROTATION)*360/16f;
			body = standingModel;
			flagRoot = standingFlag;
		}
		else
		{
			// Must be the wall banner, attaches to the side of the block with no support pillar.
			assert te.getState().getBlock()==Cloth.SHADER_BANNER_WALL.get();
			angle = te.getState().getValue(ShaderBannerWallBlock.FACING).toYRot();
			body = wallModel;
			flagRoot = wallFlag;
		}
		matrixStack.pushPose();
		matrixStack.translate(0.5F, 0, 0.5F);
		matrixStack.mulPose(new Quaternionf().rotateY(-angle*Mth.DEG_TO_RAD));
		matrixStack.scale(2f/3, -2f/3, -2f/3);

		BlockPos blockpos = te.getBlockPos();
		float phase = ((float)Math.floorMod(blockpos.getX()*7L+blockpos.getY()*9L+blockpos.getZ()*13L+time, 100L)+partialTicks)/100f;
		ModelPart flag = flagRoot.getChild("flag");
		flag.xRot = (-0.0125F+0.01F*Mth.cos((float)(Math.PI*2)*phase))*(float)Math.PI;

		VertexConsumer builder = bufferIn.getBuffer(RenderTypes.entitySolid(resourcelocation));
		flagRoot.render(matrixStack, builder, combinedLightIn, combinedOverlayIn);
		builder = Sheets.BANNER_BASE.buffer(ClientUtils.mc().getAtlasManager(), bufferIn, RenderTypes::entitySolid);
		body.render(matrixStack, builder, combinedLightIn, combinedOverlayIn);
		matrixStack.popPose();
	}

	private static final Identifier BASE_TEXTURE = Identifier.withDefaultNamespace("textures/entity/banner_base.png");
	private static final HashMap<Identifier, Identifier> CACHE = new HashMap<>();

	@Nullable
	private Identifier getBannerResourceLocation(ShaderBannerBlockEntity bannerObj)
	{
		return getShaderResourceLocation(bannerObj.shader.getShader(), bannerObj.shader.getShaderType());
	}

	@Nullable
	public static Identifier getShaderResourceLocation(Identifier shader, Identifier shaderType)
	{
		ShaderCase sCase = ShaderRegistry.getShader(shader, shaderType);

		if(sCase!=null)
		{
			ShaderLayer[] layers = sCase.getLayers();
			Identifier textureLocation = shader.withPath("bannershader/"+shader.getPath());
			ClientUtils.mc().getTextureManager().registerAndLoad(textureLocation, new IEShaderLayerCompositeTexture(textureLocation, BASE_TEXTURE, layers));
			CACHE.put(shader, textureLocation);
			return textureLocation;
		}
		return null;
	}
}
