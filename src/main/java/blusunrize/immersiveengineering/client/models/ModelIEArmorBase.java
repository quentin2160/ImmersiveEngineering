/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.models;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

/**
 * 26.1: humanoid models are animated from render states, which already cover the armor stand and zombie poses the
 * old custom animation code handled
 */
public abstract class ModelIEArmorBase extends HumanoidModel<HumanoidRenderState>
{
	public ModelIEArmorBase(ModelPart part, Function<Identifier, RenderType> renderType)
	{
		super(part, renderType);
	}
}
