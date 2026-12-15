/*
 * BluSunrize
 * Copyright (c) 2024
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.client.models.IEItemModel;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.client.ieobj.ItemCallback;
import blusunrize.immersiveengineering.common.register.IEFluids;
import blusunrize.immersiveengineering.common.register.IEItems.Misc;
import blusunrize.immersiveengineering.common.register.IEItems.Tools;
import blusunrize.immersiveengineering.common.register.IEItems.Weapons;
import blusunrize.immersiveengineering.common.register.IEPotions;
import blusunrize.immersiveengineering.common.register.IEPotions.IEPotion;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidStack;

import static blusunrize.immersiveengineering.common.fluids.PotionFluid.PotionFluidType.TEXTURE_FLOW;
import static blusunrize.immersiveengineering.common.fluids.PotionFluid.PotionFluidType.TEXTURE_STILL;

@EventBusSubscriber(value = Dist.CLIENT, modid = ImmersiveEngineering.MODID)
public class ClientExtensions
{
	@SubscribeEvent
	public static void registerFluidModels(RegisterFluidModelsEvent ev)
	{
		// 26.1: fluid textures and tints are defined through fluid models instead of IClientFluidTypeExtensions
		ev.register(
				new FluidModel.Unbaked(
						new Material(TEXTURE_STILL, true), new Material(TEXTURE_FLOW, true), null,
						new FluidTintSource()
						{
							@Override
							public int color(FluidState state)
							{
								return 0xff0000ff;
							}

							@Override
							public int colorAsStack(FluidStack stack)
							{
								var potionData = stack.get(DataComponents.POTION_CONTENTS);
								if(potionData==null)
									return 0xff0000ff;
								return 0xff000000|potionData.getColor();
							}
						}
				),
				IEFluids.POTION
		);
		for(var fluid : IEFluids.ALL_ENTRIES)
		{
			// Everything but concrete renders translucent (this used to be set in BlockRenderLayers)
			boolean translucent = fluid!=IEFluids.CONCRETE;
			ev.register(
					new FluidModel.Unbaked(
							new Material(fluid.stillTexture(), translucent), new Material(fluid.flowingTexture(), translucent),
							null, (FluidTintSource)null
					),
					fluid::getStill, fluid::getFlowing
			);
		}
	}

	@SubscribeEvent
	public static void registerItemModels(RegisterItemModelsEvent ev)
	{
		ev.register(IEApi.ieLoc("model"), IEItemModel.Unbaked.MAP_CODEC);
	}

	@SubscribeEvent
	public static void registerClientExtensions(RegisterClientExtensionsEvent ev)
	{
		// 26.1: dynamic IEOBJ items (drill, buzzsaw, chemthrower, railgun, revolver, fluorescent tube, shield) are
		// rendered by IEItemModel's special renderer, selected by their item model JSON
		for(var potion : IEPotions.REGISTER.getEntries())
		{
			var iePotion = (IEPotion)potion.get();
			ev.registerMobEffect(
					new IClientMobEffectExtensions()
					{
						@Override
						public boolean isVisibleInGui(MobEffectInstance instance)
						{
							return iePotion.showInHud;
						}

						@Override
						public boolean isVisibleInInventory(MobEffectInstance instance)
						{
							return iePotion.showInInventory;
						}
					},
					iePotion
			);
		}
	}
}
