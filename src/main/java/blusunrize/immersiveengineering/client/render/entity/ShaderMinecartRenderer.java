/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render.entity;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import blusunrize.immersiveengineering.api.shader.ShaderLayer;
import blusunrize.immersiveengineering.api.shader.ShaderRegistry;
import blusunrize.immersiveengineering.api.utils.Color4;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.cart.MinecartModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;

import java.util.List;

public class ShaderMinecartRenderer
{
	public static final ContextKey<Identifier> SHADER = new ContextKey<>(IEApi.ieLoc("minecart_shader"));
	public static Int2ObjectMap<Identifier> shadedCarts = new Int2ObjectOpenHashMap<>();

	public static void extract(AbstractMinecart entity, MinecartRenderState state)
	{
		Identifier shader = shadedCarts.get(entity.getId());
		if(shader!=null)
			state.setRenderData(SHADER, shader);
	}

	/**
	 * Called with the pose the vanilla cart body is rendered with
	 */
	public static void submit(
			MinecartModel baseModel, MinecartRenderState state, PoseStack matrixStackIn, SubmitNodeCollector collector
	)
	{
		Identifier shader = state.getRenderData(SHADER);
		if(shader==null)
			return;
		ShaderCase sCase = ShaderRegistry.getShader(shader, IEApi.ieLoc("minecart"));
		if(sCase==null)
			return;

		List<ModelPart> boxList = baseModel.root().getAllParts();
		//TODO check magic numbers
		boxList.get(5).y = 4.1F;
		ShaderLayer[] layers = sCase.getLayers();
		for(int part = 0; part < boxList.size()-1; part++)
			if(boxList.get(part)!=null)
				for(int pass = 0; pass < layers.length; pass++)
					if(sCase.shouldRenderGroupForPass(""+part, pass))
					{
						Color4 col = sCase.getRenderColor(""+part, pass, Color4.WHITE);
						RenderType type = layers[pass].getRenderType(RenderTypes.entityTranslucent(
								sCase.getTextureReplacement(Integer.toString(part), pass)
						));
						collector.submitModelPart(
								boxList.get(part), matrixStackIn, type, state.lightCoords, OverlayTexture.NO_OVERLAY,
								null, col.toInt(), null
						);
					}
	}
}
