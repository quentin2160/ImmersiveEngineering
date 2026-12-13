/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.api;

import javax.annotation.Nullable;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.gamerules.GameRules;

import blusunrize.immersiveengineering.api.utils.TagUtils;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.JsonUtils;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Random;

import static blusunrize.immersiveengineering.api.IETags.getIngot;

public class ApiUtils
{
	/**
	 * Random instance for general use. The "usual" per-world random instance can have unexpected behavior with
	 * ghostloading (in some cases the seed is set directly), this instance does not have this problem.
	 */
	public static final Random RANDOM = new Random();

	public static final RandomSource RANDOM_SOURCE = RandomSource.createThreadLocalInstance();

	public static Pair<ItemStack, Double> breakStackIntoPreciseIngots(RegistryAccess tags, ItemStack stack)
	{
		String[] keys = IEApi.prefixToIngotMap.keySet().toArray(new String[0]);
		String[] type = TagUtils.getMatchingPrefixAndRemaining(tags, stack, keys);
		if(type!=null)
		{
			Integer[] relation = IEApi.prefixToIngotMap.get(type[0]);
			if(relation!=null&&relation.length > 1)
			{
				double val = relation[0]/(double)relation[1];
				return Pair.of(IEApi.getPreferredTagStack(tags, TagUtils.createItemWrapper(getIngot(type[1]))), val);
			}
		}
		return null;
	}

	public static double getDim(Vec3 vec, int dim)
	{
		return dim==0?vec.x: (dim==1?vec.y: vec.z);
	}

	//Based on net.minecraft.entity.EntityLivingBase.knockBack
	public static void knockbackNoSource(LivingEntity entity, double strength, double xRatio, double zRatio)
	{
		entity.needsSync = true;
		Vec3 motionOld = entity.getDeltaMovement();
		Vec3 toAdd = (new Vec3(xRatio, 0.0D, zRatio)).normalize().scale(strength);
		entity.setDeltaMovement(
				motionOld.x/2.0D-toAdd.x,
				entity.onGround()?Math.min(0.4D, motionOld.y/2.0D+strength): motionOld.y,
				motionOld.z/2.0D-toAdd.z);
	}

	public static void addFutureServerTask(Level world, Runnable task, boolean forceFuture)
	{
		if(world.isClientSide())
		{
			ClientTasks.add(task, forceFuture);
			return;
		}
		MinecraftServer server = world.getServer();
		if(server==null)
			return;
		if(forceFuture)
			server.schedule(new TickTask(server.getTickCount(), task));
		else
			server.submitAsync(task);
	}

	/**
	 * Replacement for the removed boolean-returning Entity#hurt
	 */
	public static boolean hurt(Entity entity, DamageSource source, float amount)
	{
		return entity.level() instanceof ServerLevel serverLevel&&entity.hurtServer(serverLevel, source, amount);
	}

	/**
	 * Replacement for "instanceof ArmorItem && getEquipmentSlot()==slot" (ArmorItem was removed in 1.21.5)
	 */
	public static boolean isArmorFor(ItemStack stack, EquipmentSlot slot)
	{
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable!=null&&equippable.slot()==slot;
	}

	/**
	 * Replacement for AbstractFurnaceBlockEntity#isFuel (fuel values are data driven since 1.21.2)
	 */
	public static boolean isFuel(ItemStack stack)
	{
		FuelValues fuelValues = getFuelValues();
		return fuelValues!=null&&fuelValues.isFuel(stack);
	}

	@Nullable
	public static FuelValues getFuelValues()
	{
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if(server!=null)
			return server.fuelValues();
		if(FMLEnvironment.getDist().isClient())
			return ClientTasks.fuelValues();
		return null;
	}

	public static boolean doBlockDrops(Level level)
	{
		return level instanceof ServerLevel serverLevel&&serverLevel.getGameRules().get(GameRules.BLOCK_DROPS);
	}

	private static class ClientTasks
	{
		@Nullable
		static FuelValues fuelValues()
		{
			var level = net.minecraft.client.Minecraft.getInstance().level;
			return level!=null?level.fuelValues(): null;
		}

		static void add(Runnable task, boolean forceFuture)
		{
			net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
			if(forceFuture)
				mc.schedule(new TickTask(0, task));
			else
				mc.submitAsync(task);
		}
	}

	public static void addFutureServerTask(Level world, Runnable task)
	{
		addFutureServerTask(world, task, false);
	}
}
