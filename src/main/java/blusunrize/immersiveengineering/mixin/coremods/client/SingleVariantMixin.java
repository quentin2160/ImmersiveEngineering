/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.mixin.coremods.client;

import blusunrize.immersiveengineering.client.models.IEDynamicGeometry;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Bakes block state variants pointing at IE's dynamic models (OBJ, conveyors, ...) into dynamic block state models
 * instead of static quads
 */
@Mixin(SingleVariant.Unbaked.class)
public class SingleVariantMixin
{
	@Inject(method = "bake", at = @At("HEAD"), cancellable = true)
	private void bakeIEDynamicModel(ModelBaker baker, CallbackInfoReturnable<BlockStateModel> cir)
	{
		SingleVariant.Unbaked self = (SingleVariant.Unbaked)(Object)this;
		ResolvedModel model = baker.getModel(self.variant().modelLocation());
		if(model.getTopGeometry() instanceof IEDynamicGeometry)
			cir.setReturnValue(IEDynamicGeometry.bakeDynamic(model, baker, self.variant().modelState().asModelState()));
	}
}
