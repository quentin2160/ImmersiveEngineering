/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.Lib;
import blusunrize.immersiveengineering.data.blockstates.BlockStates;
import blusunrize.immersiveengineering.data.blockstates.ConnectorBlockStates;
import blusunrize.immersiveengineering.data.blockstates.MultiblockStates;
import blusunrize.immersiveengineering.data.dynregistry.WorldGenerationProvider;
import blusunrize.immersiveengineering.data.loot.AllLoot;
import blusunrize.immersiveengineering.data.loot.LootModifierProvider;
import blusunrize.immersiveengineering.data.manual.ManualDataGenerator;
import blusunrize.immersiveengineering.data.recipes.CompostMapProvider;
import blusunrize.immersiveengineering.data.recipes.RootRecipeProvider;
import blusunrize.immersiveengineering.data.tags.IEBlockTags;
import blusunrize.immersiveengineering.data.tags.IEItemTags;
import blusunrize.immersiveengineering.data.tags.MovableTags;
import blusunrize.immersiveengineering.data.tags.PoiTags;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import blusunrize.immersiveengineering.data.compat.neoforge.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = ImmersiveEngineering.MODID)
public class IEDataGenerator
{
	@SubscribeEvent
	public static void gatherData(GatherDataEvent.Client event)
	{
		ExistingFileHelper exHelper = new ExistingFileHelper(new java.util.ArrayList<>(event.getInputs()));
		DataGenerator gen = event.getGenerator();
		final var output = gen.getPackOutput();
		final var lookup = event.getLookupProvider();
		if(true)
		{
			BlockTagsProvider blockTags = new IEBlockTags(output, lookup);
			gen.addProvider(true, blockTags);
			gen.addProvider(true, new IEItemTags(output, lookup, blockTags.contentsGetter()));
			gen.addProvider(true, new FluidTags(output, lookup));
			gen.addProvider(true, new MovableTags(output, lookup));
			gen.addProvider(true, new PoiTags(output, lookup));
			gen.addProvider(true, new EntityTypeTags(output, lookup));
			gen.addProvider(true, new BiomeTags(output, lookup));
			gen.addProvider(true, new RootRecipeProvider(output, lookup));
			gen.addProvider(true, new AllLoot(output, lookup));
			gen.addProvider(true, new BlockStates(output, exHelper));
			gen.addProvider(true, new CompostMapProvider(output, lookup));
			MultiblockStates multiblocks = new MultiblockStates(output, exHelper);
			gen.addProvider(true, multiblocks);
			gen.addProvider(true, new ConnectorBlockStates(output, exHelper));
			gen.addProvider(true, new ItemModels(output, exHelper, multiblocks));
			gen.addProvider(true, new Advancements(output, lookup, exHelper));
			gen.addProvider(true, new StructureUpdater("structure/multiblocks", Lib.MODID, exHelper, output));
			gen.addProvider(true, new StructureUpdater("structure/village", Lib.MODID, exHelper, output));
			gen.addProvider(true, new DynamicModels(multiblocks, output, exHelper));
			gen.addProvider(true, new LootModifierProvider(output, lookup));
			gen.addProvider(true, new Language(output, exHelper, "en_us"));
			for(final DataProvider provider : WorldGenerationProvider.makeProviders(output, lookup, exHelper))
				gen.addProvider(true, provider);
			ManualDataGenerator.addProviders(gen, exHelper);
		}
	}
}
