/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.mixin.coremods.client;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Unique;
import blusunrize.immersiveengineering.client.render.IEBipedLayerRenderer;
import blusunrize.immersiveengineering.common.blocks.CrateItem;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * 26.1: models are animated (and part visibility set) right before drawing, so IE hides model parts here: the head of
 * entities "shot" by the birthday party easter egg and the upper body of players crouching in a crate.
 */
@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin
{
	@Unique
	private static final List<ModelPart> IE_HIDDEN_PARTS = new ArrayList<>();

	@Inject(
			method = "renderModel",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V", shift = Shift.AFTER)
	)
	private void ie$hideParts(
			SubmitNodeStorage.ModelSubmit<?> submit, RenderType renderType, VertexConsumer buffer,
			OutlineBufferSource outlineBuffers, MultiBufferSource.BufferSource crumblingBuffers, CallbackInfo ci
	)
	{
		ie$applyVisibility(submit.model(), submit.state());
	}

	@Inject(method = "renderModel", at = @At("RETURN"))
	private void ie$restoreParts(
			SubmitNodeStorage.ModelSubmit<?> submit, RenderType renderType, VertexConsumer buffer,
			OutlineBufferSource outlineBuffers, MultiBufferSource.BufferSource crumblingBuffers, CallbackInfo ci
	)
	{
		for(ModelPart part : IE_HIDDEN_PARTS)
			part.visible = true;
		IE_HIDDEN_PARTS.clear();
	}

	@Unique
	private static void ie$hide(ModelPart part)
	{
		if(part.visible)
		{
			part.visible = false;
			IE_HIDDEN_PARTS.add(part);
		}
	}

	@Unique
	private static void ie$applyVisibility(Model<?> model, Object state)
	{
		if(!(state instanceof LivingEntityRenderState livingState))
			return;
		LivingEntity entity = livingState.getRenderData(IEBipedLayerRenderer.ENTITY);
		if(entity==null)
			return;
		if(model instanceof HeadedModel headed&&entity.getPersistentData().contains("headshot"))
			ie$hide(headed.getHead());
		if(model instanceof PlayerModel playerModel&&entity instanceof Player player&&player.isCrouching()
				&&player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof CrateItem)
			for(ModelPart part : List.of(
					playerModel.leftArm, playerModel.leftSleeve, playerModel.rightArm, playerModel.rightSleeve,
					playerModel.head, playerModel.hat
			))
				ie$hide(part);
	}
}
