/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.fakeworld;

import net.minecraft.world.Difficulty;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;

public class FakeSpawnInfo implements WritableLevelData
{
	private LevelData.RespawnData respawnData = LevelData.RespawnData.DEFAULT;

	@Override
	public void setSpawn(LevelData.RespawnData respawnData)
	{
		this.respawnData = respawnData;
	}

	@Override
	public LevelData.RespawnData getRespawnData()
	{
		return respawnData;
	}

	@Override
	public long getGameTime()
	{
		return 0;
	}

	@Override
	public boolean isHardcore()
	{
		return false;
	}

	@Override
	public Difficulty getDifficulty()
	{
		return Difficulty.PEACEFUL;
	}

	@Override
	public boolean isDifficultyLocked()
	{
		return false;
	}
}
