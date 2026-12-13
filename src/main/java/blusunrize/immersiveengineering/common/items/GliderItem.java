/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.items;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.core.component.DataComponents;
import blusunrize.immersiveengineering.api.utils.RegistryIds;
import net.minecraft.world.InteractionResult;
import blusunrize.immersiveengineering.api.IETags;
import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.common.util.IESounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

/**
 * 26.1: gliding is driven by the GLIDER + EQUIPPABLE components (vanilla handles flight and base durability loss).
 * The extra damage when flying too fast is applied from inventoryTick.
 */
public class GliderItem extends IEBaseItem
{
	public GliderItem()
	{
		super(RegistryIds.itemProperties().stacksTo(1).durability(216)
				.component(DataComponents.GLIDER, Unit.INSTANCE)
				.equippable(EquipmentSlot.CHEST)
				.repairable(IETags.fabricHemp));
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot)
	{
		super.inventoryTick(stack, level, owner, slot);
		if(slot!=EquipmentSlot.CHEST||!(owner instanceof LivingEntity entity)||!entity.isFallFlying())
			return;
		int flightTicks = entity.getFallFlyingTicks();
		if(flightTicks%10!=0)
			return;
		// if the player goes too fast, the glider takes additional damage
		double speed = entity.getDeltaMovement().length();
		if(speed <= 1.5)
			return;
		if(entity instanceof Player player)
			player.sendOverlayMessage(Component.translatable(Lib.CHAT_INFO+"glider.too_fast"));
		// It also makes worrying noises!
		if((flightTicks+40)%60==0)
			level.playSound(null, entity, IESounds.glider.value(), SoundSource.PLAYERS, 1, 1);
		if(flightTicks%20==0)
			// Unlike an Elytra, this glider can completely break due to the extra damage at speed
			stack.hurtAndBreak(2, entity, EquipmentSlot.CHEST);
	}
}
