/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.entities;

import net.minecraft.util.random.WeightedList;
import net.minecraft.sounds.SoundEvents;
import java.util.Optional;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import blusunrize.immersiveengineering.api.utils.ValueIOCompat;
import net.minecraft.core.HolderLookup;

import blusunrize.immersiveengineering.common.register.IEEntityTypes;
import blusunrize.immersiveengineering.common.util.DirectionalMiningExplosion;
import blusunrize.immersiveengineering.mixin.accessors.TNTEntityAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nonnull;

public class GunpowderBarrelEntity extends PrimedTnt
{
	private float size;
	private Explosion.BlockInteraction mode = BlockInteraction.DESTROY;
	private boolean isFlaming = false;
	public BlockState block;
	private Component name;

	private static final EntityDataAccessor<BlockState> dataMarker_block = SynchedEntityData.defineId(GunpowderBarrelEntity.class, EntityDataSerializers.BLOCK_STATE);
	private static final EntityDataAccessor<Integer> dataMarker_fuse = SynchedEntityData.defineId(GunpowderBarrelEntity.class, EntityDataSerializers.INT);

	public GunpowderBarrelEntity(EntityType<GunpowderBarrelEntity> type, Level world)
	{
		super(type, world);
	}

	public GunpowderBarrelEntity(Level world, BlockPos pos, LivingEntity igniter, BlockState blockstate, float size)
	{
		super(IEEntityTypes.EXPLOSIVE.get(), world);
		this.setPos(pos.getX()+.5, pos.getY()+.5, pos.getZ()+.5);
		this.setFuse(80);
		this.xo = getX();
		this.yo = getY();
		this.zo = getZ();
		((TNTEntityAccess)this).setOwner(EntityReference.of(igniter));
		this.size = size;
		this.block = blockstate;
		this.setBlockSynced();
	}

	public GunpowderBarrelEntity setMode(BlockInteraction smoke)
	{
		this.mode = smoke;
		return this;
	}

	public GunpowderBarrelEntity setFlaming(boolean fire)
	{
		this.isFlaming = fire;
		return this;
	}

	@Override
	protected void defineSynchedData(Builder builder)
	{
		super.defineSynchedData(builder);
		builder.define(dataMarker_block, Blocks.AIR.defaultBlockState());
		builder.define(dataMarker_fuse, 0);
	}

	private void setBlockSynced()
	{
		if(this.block!=null)
		{
			this.entityData.set(dataMarker_block, this.block);
			this.entityData.set(dataMarker_fuse, this.getFuse());
		}
	}

	private void getBlockSynced()
	{
		this.block = this.entityData.get(dataMarker_block);
		if(this.block.isAir())
			this.block = null;
		this.setFuse(this.entityData.get(dataMarker_fuse));
	}

	@Nonnull
	@Override
	public Component getName()
	{
		if(this.block!=null&&name==null)
		{
			ItemStack s = new ItemStack(this.block.getBlock(), 1);
			if(!s.isEmpty()&&s.getItem()!=Items.AIR)
				name = s.getHoverName();
		}
		if(name!=null)
			return name;
		return super.getName();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput valueOutput)
	{
		CompoundTag tagCompound = new CompoundTag();
		try
		{
		super.addAdditionalSaveData(valueOutput);
		tagCompound.putFloat("explosionPower", size);
		tagCompound.putInt("explosionSmoke", mode.ordinal());
		tagCompound.putBoolean("explosionFire", isFlaming);
		if(this.block!=null)
			tagCompound.putInt("block", Block.getId(this.block));
		} finally
		{
			ValueIOCompat.writeAll(valueOutput, tagCompound);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput valueInput)
	{
		CompoundTag tagCompound = ValueIOCompat.readAll(valueInput);
		super.readAdditionalSaveData(valueInput);
		size = tagCompound.getFloatOr("explosionPower", 0);
		mode = BlockInteraction.values()[tagCompound.getIntOr("explosionSmoke", 0)];
		isFlaming = tagCompound.getBooleanOr("explosionFire", false);
		if(tagCompound.contains("block"))
			this.block = Block.stateById(tagCompound.getIntOr("block", 0));
	}


	@Override
	public void tick()
	{
		if(level().isClientSide()&&this.block==null)
			this.getBlockSynced();

		this.xo = this.getX();
		this.yo = this.getY();
		this.zo = this.getZ();
		if(!this.isNoGravity())
		{
			this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
		}

		this.move(MoverType.SELF, this.getDeltaMovement());
		this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
		if(this.onGround())
		{
			this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
		}
		int newFuse = this.getFuse()-1;
		this.setFuse(newFuse);
		if(newFuse < 0)
		{
			if(level() instanceof ServerLevel serverLevel)
			{
				DirectionalMiningExplosion explosion = new DirectionalMiningExplosion(serverLevel, this, getX(), getY(), getZ(), isFlaming);
				if(!EventHooks.onExplosionStart(serverLevel, explosion))
				{
					int blockCount = explosion.explode();
					for(ServerPlayer serverplayer : serverLevel.players())
						if(serverplayer.distanceToSqr(getX(), getY(), getZ()) < 4096.0)
							serverplayer.connection.send(new ClientboundExplodePacket(
									explosion.center(), 5, blockCount,
									Optional.ofNullable(explosion.getHitPlayers().get(serverplayer)),
									ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE, WeightedList.of()
							));
				}
			}
			this.discard();
		}
		else
		{
			this.updateFluidInteraction();
			this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY()+0.5D, this.getZ(), 0.0D, 0.0D, 0.0D);
		}
	}

}