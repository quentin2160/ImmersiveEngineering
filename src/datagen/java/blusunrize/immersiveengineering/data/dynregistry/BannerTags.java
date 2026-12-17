/*
 * BluSunrize
 * Copyright (c) 2024
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.dynregistry;

import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.common.register.IEBannerPatterns;
import blusunrize.immersiveengineering.common.register.IEBannerPatterns.BannerEntry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.entity.BannerPattern;
import blusunrize.immersiveengineering.data.compat.neoforge.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class BannerTags extends KeyTagProvider<BannerPattern>
{
	public BannerTags(PackOutput output, CompletableFuture<Provider> provider, @Nullable ExistingFileHelper existingFileHelper)
	{
		super(output, Registries.BANNER_PATTERN, provider, Lib.MODID);
	}

	@Override
	protected void addTags(Provider p_256380_)
	{
		for(BannerEntry entry : IEBannerPatterns.ALL_BANNERS)
			entry.patterns().forEach(tag(entry.tag())::add);
	}

	public static void bootstrap(BootstrapContext<BannerPattern> ctx)
	{
		for(BannerEntry entry : IEBannerPatterns.ALL_BANNERS)
			for(var pattern : entry.patterns())
				ctx.register(
						pattern,
						new BannerPattern(pattern.identifier(), "block.minecraft.banner."+pattern.identifier().toShortLanguageKey())
				);
	}
}
