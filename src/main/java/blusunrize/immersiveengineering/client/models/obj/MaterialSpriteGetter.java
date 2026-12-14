/*
 * BluSunrize
 * Copyright (c) 2021
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.client.models.obj;

import blusunrize.immersiveengineering.api.client.ieobj.IEOBJCallback;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.client.ClientUtils;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.function.BiFunction;

/**
 * (material name, texture name) -> sprite, taking callback and shader replacements into account
 */
public class MaterialSpriteGetter<T> implements BiFunction<String, String, TextureAtlasSprite>
{
	private final Map<String, TextureAtlasSprite> modelSprites;
	private final TextureAtlasSprite fallback;
	private final String groupName;
	private final IEOBJCallback<T> callback;
	private final T key;
	private final ShaderCase shaderCase;

	private int renderPass = 0;

	public MaterialSpriteGetter(
			Map<String, TextureAtlasSprite> modelSprites, TextureAtlasSprite fallback, String groupName,
			IEOBJCallback<T> callback, T key, ShaderCase shaderCase
	)
	{
		this.modelSprites = modelSprites;
		this.fallback = fallback;
		this.groupName = groupName;
		this.callback = callback;
		this.key = key;
		this.shaderCase = shaderCase;
	}

	/**
	 * Set the renderpass for use by the shader case
	 */
	public void setRenderPass(int pass)
	{
		this.renderPass = pass;
	}

	@Override
	public TextureAtlasSprite apply(String material, String texture)
	{
		TextureAtlasSprite sprite = null;
		if(callback!=null)
			sprite = callback.getTextureReplacement(key, groupName, material);
		if(shaderCase!=null)
		{
			Identifier rl = shaderCase.getTextureReplacement(groupName, renderPass);
			if(rl!=null)
				sprite = ClientUtils.getSprite(rl);
		}
		if(sprite==null)
			sprite = modelSprites.getOrDefault(texture, fallback);
		return sprite;
	}
}
