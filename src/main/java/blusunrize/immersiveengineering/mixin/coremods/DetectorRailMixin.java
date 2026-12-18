/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.mixin.coremods;

import blusunrize.immersiveengineering.common.entities.IEMinecartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DetectorRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Predicate;

/**
 * 26.1: NeoForge no longer lets minecarts provide a comparator level for detector rails (getComparatorLevel)
 */
@Mixin(DetectorRailBlock.class)
public abstract class DetectorRailMixin
{
	@Shadow
	protected abstract <T extends AbstractMinecart> List<T> getInteractingMinecartOfType(
			Level level, BlockPos pos, Class<T> type, Predicate<Entity> containerEntitySelector
	);

	@Inject(method = "getAnalogOutputSignal", at = @At("HEAD"), cancellable = true)
	private void ie$minecartComparatorLevel(
			BlockState state, Level level, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir
	)
	{
		if(!state.getValue(DetectorRailBlock.POWERED))
			return;
		List<IEMinecartEntity> carts = getInteractingMinecartOfType(level, pos, IEMinecartEntity.class, e -> true);
		if(!carts.isEmpty())
			cir.setReturnValue(carts.get(0).getComparatorLevel());
	}
}
