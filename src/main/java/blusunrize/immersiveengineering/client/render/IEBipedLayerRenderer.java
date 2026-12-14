/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.client.compat.RecordingBufferSource;
import blusunrize.immersiveengineering.client.models.ModelEarmuffs;
import blusunrize.immersiveengineering.client.models.ModelGlider;
import blusunrize.immersiveengineering.client.models.ModelPowerpack;
import blusunrize.immersiveengineering.client.render.entity.IEModelLayers;
import blusunrize.immersiveengineering.client.utils.RenderUtils;
import blusunrize.immersiveengineering.common.items.EarmuffsItem;
import blusunrize.immersiveengineering.common.items.GliderItem;
import blusunrize.immersiveengineering.common.items.IEItemInterfaces.IColouredItem;
import blusunrize.immersiveengineering.common.items.PowerpackItem;
import blusunrize.immersiveengineering.common.blocks.CrateItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Renders earmuffs, gliders, powerpacks and carried crates on living entities.
 * 26.1: layers only see render states, the entity is stored in the render state by a render state modifier
 * (see ClientProxy).
 */
public class IEBipedLayerRenderer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M>
{
	public static final ContextKey<LivingEntity> ENTITY = new ContextKey<>(ImmersiveEngineering.rl("rendered_entity"));

	private static ModelEarmuffs earmuffModel;
	private static ModelGlider gliderModel;

	public IEBipedLayerRenderer(RenderLayerParent<S, M> entityRendererIn, EntityModelSet models)
	{
		super(entityRendererIn);
		if(earmuffModel==null)
			earmuffModel = new ModelEarmuffs(models.bakeLayer(IEModelLayers.EARMUFFS));
		if(gliderModel==null)
			gliderModel = new ModelGlider(models.bakeLayer(IEModelLayers.GLIDER));
	}

	private static final Identifier EARMUFF_OVERLAY = ImmersiveEngineering.rl("textures/models/earmuffs_overlay.png");
	private static final Identifier EARMUFF_TEXTURE = ImmersiveEngineering.rl("textures/models/earmuffs.png");
	private static final Identifier GLIDER_TEXTURE = ImmersiveEngineering.rl("textures/models/glider.png");

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot)
	{
		LivingEntity living = state.getRenderData(ENTITY);
		if(living==null)
			return;
		RecordingBufferSource buffers = new RecordingBufferSource();
		render(new PoseStack(), buffers, light, living, state);
		buffers.submitTo(poseStack, collector);
	}

	private void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, LivingEntity living, S state)
	{
		HumanoidRenderState humanoidState = state instanceof HumanoidRenderState hs?hs: new HumanoidRenderState();
		ItemStack earmuffs = EarmuffsItem.EARMUFF_GETTERS.getFrom(living);
		if(!earmuffs.isEmpty())
		{
			earmuffModel.setupAnim(humanoidState);
			RenderType type = earmuffModel.renderType(EARMUFF_OVERLAY);
			earmuffModel.renderToBuffer(matrixStackIn, bufferIn.getBuffer(type), packedLightIn, OverlayTexture.NO_OVERLAY, -1);
			int colour = ((IColouredItem)earmuffs.getItem()).getColourForIEItem(earmuffs, 0);
			type = earmuffModel.renderType(EARMUFF_TEXTURE);
			earmuffModel.renderToBuffer(matrixStackIn, bufferIn.getBuffer(type), packedLightIn, OverlayTexture.NO_OVERLAY, colour|0xff000000);
		}

		ItemStack powerpack = PowerpackItem.POWERPACK_GETTER.getFrom(living);
		if(!powerpack.isEmpty())
			ModelPowerpack.render(
					living, powerpack, this.getParentModel(), living.isCrouching(), state.isBaby,
					matrixStackIn, bufferIn, packedLightIn
			);

		ItemStack chest = living.getItemBySlot(EquipmentSlot.CHEST);
		if(chest.getItem() instanceof GliderItem)
		{
			gliderModel.setupAnim(humanoidState);
			gliderModel.body.getChild("glider").visible = living.isFallFlying();
			RenderType type = gliderModel.renderType(GLIDER_TEXTURE);
			gliderModel.renderToBuffer(matrixStackIn, bufferIn.getBuffer(type), packedLightIn, OverlayTexture.NO_OVERLAY, -1);
		}
		else if(chest.getItem() instanceof CrateItem crateItem&&living instanceof Player player&&player.isCrouching())
		{
			matrixStackIn.pushPose();
			matrixStackIn.translate(-.5f, -.3f, -.375f);
			RenderUtils.renderBlock(crateItem.getBlock().defaultBlockState(), matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY);
			matrixStackIn.popPose();
		}
	}
}
