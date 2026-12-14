/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client.render.tile;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.client.models.BakedIEModel;
import blusunrize.immersiveengineering.client.models.IEDynamicGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;

/**
 * A model loaded on its own (not attached to a block state), used by block entity and entity renderers
 */
@EventBusSubscriber(modid = ImmersiveEngineering.MODID, value = Dist.CLIENT)
public class DynamicModel
{
	private static final List<DynamicModel> MODELS = new ArrayList<>();

	@SubscribeEvent
	public static void registerModels(ModelEvent.RegisterStandalone ev)
	{
		for(DynamicModel model : MODELS)
			ev.register(model.key, new SimpleUnbakedStandaloneModel<>(
					model.name, (resolved, baker, debugName) -> IEDynamicGeometry.bakeAny(resolved, baker, BlockModelRotation.IDENTITY)
			));
	}

	private final Identifier name;
	private final StandaloneModelKey<BakedIEModel> key;

	public DynamicModel(String desc)
	{
		this.name = IEApi.ieLoc("dynamic/"+desc);
		this.key = new StandaloneModelKey<>(name::toString);
		MODELS.add(this);
	}

	public BakedIEModel get()
	{
		return Minecraft.getInstance().getModelManager().getStandaloneModel(key);
	}

	public List<BakedQuad> getNullQuads()
	{
		return getNullQuads(ModelData.EMPTY);
	}

	public List<BakedQuad> getNullQuads(ModelData data)
	{
		return get().getQuads(null, null, ApiUtils.RANDOM_SOURCE, data);
	}

	public Identifier getName()
	{
		return name;
	}
}
