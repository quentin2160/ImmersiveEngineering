/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.fakeworld;

import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.neoforged.neoforge.entity.PartEntity;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.core.HolderSet;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.LevelTickAccess;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Predicate;

public class TemplateWorld extends Level
{
	private static final DimensionType DIMENSION_TYPE = new DimensionType(
			false, false, false, false, 1, 0, 256, 256,
			BlockTags.INFINIBURN_OVERWORLD, 0,
			new DimensionType.MonsterSettings(ConstantInt.ZERO, 0),
			DimensionType.Skybox.NONE, CardinalLighting.Type.DEFAULT, EnvironmentAttributeMap.EMPTY,
			HolderSet.empty(), Optional.empty()
	);
	private static final Identifier DIMENSION_TYPE_ID = ImmersiveEngineering.rl("multiblock_preview");

	private static final Holder<DimensionType> STRUCTURE_DIMENSION = new FakeRegisteredHolder<>(
			DIMENSION_TYPE, ResourceKey.create(Registries.DIMENSION_TYPE, DIMENSION_TYPE_ID)
	);

	private final Map<MapId, MapItemSavedData> maps = new HashMap<>();
	private final Scoreboard scoreboard = new Scoreboard();
	private final TemplateChunkProvider chunkProvider;
	private final TickRateManager tickRateManager = new TickRateManager();

	public static LevelReader createSingleBlock(BlockState stateAtZero, RegistryAccess regAccess)
	{
		return new TemplateWorld(
				List.of(new StructureBlockInfo(BlockPos.ZERO, stateAtZero, null)), bp -> true, regAccess
		);
	}

	public TemplateWorld(List<StructureBlockInfo> blocks, Predicate<BlockPos> shouldShow, RegistryAccess regAccess)
	{
		super(
				new FakeSpawnInfo(), Level.OVERWORLD, regAccess, STRUCTURE_DIMENSION,
				true, false, 0, 0
		);
		this.chunkProvider = new TemplateChunkProvider(blocks, this, shouldShow);
	}

	@Override
	public void sendBlockUpdated(@Nonnull BlockPos pos, @Nonnull BlockState oldState, @Nonnull BlockState newState, int flags)
	{
	}

	@Override
	public void playSeededSound(@Nullable Entity p_262953_, double p_263004_, double p_263398_, double p_263376_, Holder<SoundEvent> p_263359_, SoundSource p_263020_, float p_263055_, float p_262914_, long p_262991_)
	{
	}

	@Override
	public void playSeededSound(@Nullable Entity p_220372_, Entity p_220373_, Holder<SoundEvent> p_263500_, SoundSource p_220375_, float p_220376_, float p_220377_, long p_220378_)
	{
	}

	@Nonnull
	@Override
	public String gatherChunkSourceStats()
	{
		return "";
	}

	@Nullable
	@Override
	public Entity getEntity(int id)
	{
		return null;
	}

	@Override
	public TickRateManager tickRateManager()
	{
		return tickRateManager;
	}

	@Nullable
	@Override
	public MapItemSavedData getMapData(MapId p_324234_)
	{
		return maps.get(p_324234_);
	}



	@Override
	public void destroyBlockProgress(int breakerId, @Nonnull BlockPos pos, int progress)
	{
	}

	@Nonnull
	@Override
	public Scoreboard getScoreboard()
	{
		return scoreboard;
	}

	@Nonnull
	@Override
	public RecipeAccess recipeAccess()
	{
		return clientWorld().recipeAccess();
	}

	@Override
	public ClockManager clockManager()
	{
		return clientWorld().clockManager();
	}

	@Override
	public EnvironmentAttributeSystem environmentAttributes()
	{
		return clientWorld().environmentAttributes();
	}

	@Override
	public FuelValues fuelValues()
	{
		return clientWorld().fuelValues();
	}

	@Override
	public Collection<? extends PartEntity<?>> dragonParts()
	{
		return List.of();
	}

	@Override
	public void explode(
			@Nullable Entity source, @Nullable DamageSource damageSource, @Nullable ExplosionDamageCalculator damageCalculator,
			double x, double y, double z, float r, boolean fire, ExplosionInteraction interactionType,
			ParticleOptions smallExplosionParticles, ParticleOptions largeExplosionParticles,
			WeightedList<ExplosionParticleInfo> blockParticles, Holder<SoundEvent> explosionSound
	)
	{
	}

	@Override
	public void setRespawnData(LevelData.RespawnData respawnData)
	{
		((FakeSpawnInfo)getLevelData()).setSpawn(respawnData);
	}

	@Override
	public LevelData.RespawnData getRespawnData()
	{
		return getLevelData().getRespawnData();
	}

	private final WorldBorder worldBorder = new WorldBorder();

	@Override
	public WorldBorder getWorldBorder()
	{
		return worldBorder;
	}

	@Override
	public int getSeaLevel()
	{
		return 0;
	}

	private static Level clientWorld()
	{
		return Objects.requireNonNull(ImmersiveEngineering.proxy.getClientWorld());
	}

	@Nonnull
	@Override
	protected LevelEntityGetter<Entity> getEntities()
	{
		return new EmptyLevelEntityGetter<>();
	}

	@Nonnull
	@Override
	public LevelTickAccess<Block> getBlockTicks()
	{
		return new EmptyTickAccess<>();
	}

	@Nonnull
	@Override
	public LevelTickAccess<Fluid> getFluidTicks()
	{
		return new EmptyTickAccess<>();
	}

	@Nonnull
	@Override
	public ChunkSource getChunkSource()
	{
		return chunkProvider;
	}

	@Override
	public void levelEvent(@Nullable Entity player, int type, @Nonnull BlockPos pos, int data)
	{
	}

	@Override
	public void gameEvent(Holder<GameEvent> p_316267_, Vec3 p_220405_, Context p_220406_)
	{

	}

	@Nonnull
	@Override
	public RegistryAccess registryAccess()
	{
		Level clientWorld = ImmersiveEngineering.proxy.getClientWorld();
		return Objects.requireNonNull(clientWorld).registryAccess();
	}

	@Override
	public PotionBrewing potionBrewing()
	{
		return null;
	}





	@Override
	public FeatureFlagSet enabledFeatures()
	{
		return ImmersiveEngineering.proxy.getClientWorld().enabledFeatures();
	}


	@Nonnull
	@Override
	public List<? extends Player> players()
	{
		return ImmutableList.of();
	}

	@Nonnull
	@Override
	public Holder<Biome> getUncachedNoiseBiome(int x, int y, int z)
	{
		return registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
	}

}
