/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render.entity;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.common.entities.illager.Commando;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;

public class CommandoRenderer extends IllagerRenderer<Commando, IEIllagerRenderState>
{
	private static final Identifier TEXTURE = IEApi.ieLoc("textures/entity/illager/commando.png");

	public CommandoRenderer(EntityRendererProvider.Context p_174354_)
	{
		super(p_174354_, new IllagerModel<>(p_174354_.bakeLayer(ModelLayers.PILLAGER))
		{
			@Override
			public void setupAnim(IEIllagerRenderState entity)
			{
				super.setupAnim(entity);
				boolean isLefthanded = entity.leftHanded;
				ModelPart rightArm = this.root().getChild("right_arm");
				ModelPart leftArm = this.root().getChild("left_arm");
				ModelPart head = this.root().getChild("head");
				if(entity.blocking)
					if(isLefthanded)
					{
						rightArm.xRot = rightArm.xRot*0.5F-0.9424779F;
						rightArm.yRot = (-(float)Math.PI/6F);
					}
					else
					{
						leftArm.xRot = leftArm.xRot*0.5F-0.9424779F;
						leftArm.yRot = ((float)Math.PI/6F);
					}
				if(entity.armPose==IllagerArmPose.NEUTRAL&&entity.aiming)
					if(isLefthanded)
					{
						leftArm.xRot = -1.39626f+head.xRot;
						leftArm.yRot = .08726f+head.yRot;
					}
					else
					{
						rightArm.xRot = -1.39626f+head.xRot;
						rightArm.yRot = -.08726f+head.yRot;
					}
			}
		}, 0.5F);
		this.model.getHat().visible = true;
		this.addLayer(new ItemInHandLayer<>(this));
	}

	@Override
	public IEIllagerRenderState createRenderState()
	{
		return new IEIllagerRenderState();
	}

	@Override
	public void extractRenderState(Commando entity, IEIllagerRenderState state, float partialTicks)
	{
		super.extractRenderState(entity, state, partialTicks);
		state.blocking = entity.isBlocking();
		state.leftHanded = entity.isLeftHanded();
		state.aiming = entity.isAiming();
	}

	@Override
	public Identifier getTextureLocation(IEIllagerRenderState state)
	{
		return TEXTURE;
	}
}
