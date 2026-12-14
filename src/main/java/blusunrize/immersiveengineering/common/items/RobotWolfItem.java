/*
 * BluSunrize
 * Copyright (c) 2025
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.items;

import net.minecraft.core.component.DataComponents;
import blusunrize.immersiveengineering.api.utils.RegistryIds;
import blusunrize.immersiveengineering.api.utils.TooltipCompat;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;

import blusunrize.immersiveengineering.api.IETags;
import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.api.utils.ItemUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;

import java.util.List;
import java.util.Objects;

import static blusunrize.immersiveengineering.api.IEApi.ieLoc;

@EventBusSubscriber(modid = Lib.MODID)
public class RobotWolfItem extends IEBaseItem
{
	public static Identifier REGISTRY_KEY = ieLoc("robot");

	public RobotWolfItem()
	{
		super(RegistryIds.itemProperties().stacksTo(1));
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx)
	{
		Level level = ctx.getLevel();
		Player player = ctx.getPlayer();
		if(!(level instanceof ServerLevel)||player==null)
			return InteractionResult.SUCCESS;
		else
		{
			ItemStack itemstack = ctx.getItemInHand();
			BlockPos targetPos = ctx.getClickedPos();
			Direction direction = ctx.getClickedFace();
			BlockState blockstate = level.getBlockState(targetPos);

			BlockPos spawnPos;
			if(blockstate.getCollisionShape(level, targetPos).isEmpty())
				spawnPos = targetPos;
			else
				spawnPos = targetPos.relative(direction);

			Wolf wolf = EntityType.WOLF.spawn((ServerLevel)level, itemstack, player, spawnPos, EntitySpawnReason.SPAWN_ITEM_USE, true, !Objects.equals(targetPos, spawnPos)&&direction==Direction.UP);
			if(wolf!=null)
			{
				// Set variant, tame and buff it
				level.registryAccess().lookupOrThrow(Registries.WOLF_VARIANT).get(REGISTRY_KEY).ifPresent(variant -> wolf.setComponent(DataComponents.WOLF_VARIANT, variant));
				wolf.tame(player);
				wolf.setOrderedToSit(true);
				wolf.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6);
				wolf.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50);
				wolf.setHealth(50);
				// Consume item
				itemstack.shrink(1);
				level.gameEvent(player, GameEvent.ENTITY_PLACE, targetPos);
			}

			return InteractionResult.CONSUME;
		}
	}


	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag)
	{
		List<Component> list = TooltipCompat.forward(tooltipAdder);
	}

	@SubscribeEvent
	public static void onWolfInteract(EntityInteractSpecific event)
	{
		if(!(event.getTarget() instanceof Wolf wolf)||!wolf.get(DataComponents.WOLF_VARIANT).is(RobotWolfItem.REGISTRY_KEY))
			// Only affect robot wolves
			return;

		ItemStack stack = event.getItemStack();
		if(wolf.isFood(stack)||stack.getItem() instanceof SpawnEggItem)
		{
			// Robot wolves do not use normal food and don't interact with spawn eggs
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
		}
		else if(wolf.getHealth() < wolf.getMaxHealth())
		{
			// Robot wolves are repaired with hammers & plates
			ItemUtils.isHoldingBoth(event.getEntity(), IETags.hammers, IETags.repairsAutomaton).ifPresent(heldItems -> {
				wolf.heal(16);
				// Damage the hammer, consume the plate
				heldItems.getFirst().stack().hurtAndBreak(1, event.getEntity(), heldItems.getFirst().slot());
				heldItems.getSecond().stack().consume(1, event.getEntity());
				event.getEntity().playSound(SoundEvents.ANVIL_USE);
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.SUCCESS);
			});
		}
	}
}
