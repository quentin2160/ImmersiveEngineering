/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 26.1 replacement for the texture/tint getters of IClientFluidTypeExtensions, backed by the fluid models
 */
public final class FluidRenderUtils
{
	private FluidRenderUtils()
	{
	}

	public static FluidModel getModel(Fluid fluid)
	{
		return Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
	}

	public static TextureAtlasSprite getStillSprite(FluidStack stack)
	{
		return getStillSprite(stack.getFluid());
	}

	public static TextureAtlasSprite getStillSprite(Fluid fluid)
	{
		return getModel(fluid).stillMaterial().sprite();
	}

	public static TextureAtlasSprite getFlowingSprite(Fluid fluid)
	{
		return getModel(fluid).flowingMaterial().sprite();
	}

	/**
	 * @return the ARGB tint of the given stack, -1 (white) if the fluid is untinted
	 */
	public static int getTint(FluidStack stack)
	{
		FluidTintSource tint = getModel(stack.getFluid()).fluidTintSource();
		return tint!=null?tint.colorAsStack(stack): -1;
	}
}
