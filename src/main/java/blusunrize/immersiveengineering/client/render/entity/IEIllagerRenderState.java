/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render.entity;

import net.minecraft.client.renderer.entity.state.IllagerRenderState;

/**
 * Extra animation data for IE's illagers (26.1 models only see render states, not entities)
 */
public class IEIllagerRenderState extends IllagerRenderState
{
	public boolean blocking;
	public boolean leftHanded;
	public boolean aiming;
}
