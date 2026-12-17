/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.common.util.compat.jei;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.*;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public class JEIRecipeTypes
{
	public static final IRecipeHolderType<AlloyRecipe> ALLOY = create(IERecipeTypes.ALLOY);
	public static final IRecipeHolderType<ArcFurnaceRecipe> ARC_FURNACE = create(IERecipeTypes.ARC_FURNACE);
	public static final IRecipeHolderType<ArcFurnaceRecipe> ARC_FURNACE_RECYCLING = createManual(IEApi.ieLoc("arc_recycling"));
	public static final IRecipeHolderType<BlastFurnaceFuel> BLAST_FUEL = create(IERecipeTypes.BLAST_FUEL);
	public static final IRecipeHolderType<BlastFurnaceRecipe> BLAST_FURNACE = create(IERecipeTypes.BLAST_FURNACE);
	public static final IRecipeHolderType<BlueprintCraftingRecipe> BLUEPRINT = create(IERecipeTypes.BLUEPRINT);
	public static final IRecipeHolderType<BottlingMachineRecipe> BOTTLING_MACHINE = create(IERecipeTypes.BOTTLING_MACHINE);
	public static final IRecipeHolderType<BottlingMachineRecipe> BOTTLING_MACHINE_BUCKETS = createManual(IEApi.ieLoc("bottling_buckets"));
	public static final IRecipeHolderType<BottlingMachineRecipe> BOTTLING_MACHINE_POTIONS = createManual(IEApi.ieLoc("bottling_potions"));
	public static final IRecipeHolderType<ClocheRecipe> CLOCHE = create(IERecipeTypes.CLOCHE);
	public static final IRecipeHolderType<ClocheFertilizer> CLOCHE_FERTILIZER = create(IERecipeTypes.FERTILIZER);
	public static final IRecipeHolderType<CokeOvenRecipe> COKE_OVEN = create(IERecipeTypes.COKE_OVEN);
	public static final IRecipeHolderType<CrusherRecipe> CRUSHER = create(IERecipeTypes.CRUSHER);
	public static final IRecipeHolderType<FermenterRecipe> FERMENTER = create(IERecipeTypes.FERMENTER);
	public static final IRecipeHolderType<MetalPressRecipe> METAL_PRESS = create(IERecipeTypes.METAL_PRESS);
	public static final IRecipeHolderType<MixerRecipe> MIXER = create(IERecipeTypes.MIXER);
	public static final IRecipeHolderType<MixerRecipe> MIXER_POTIONS = createManual(IEApi.ieLoc("mixer_potions"));
	public static final IRecipeHolderType<RefineryRecipe> REFINERY = create(IERecipeTypes.REFINERY);
	public static final IRecipeHolderType<SawmillRecipe> SAWMILL = create(IERecipeTypes.SAWMILL);
	public static final IRecipeHolderType<SqueezerRecipe> SQUEEZER = create(IERecipeTypes.SQUEEZER);

	private static <T extends Recipe<?>>
	IRecipeHolderType<T> create(IERecipeTypes.TypeWithClass<T> type)
	{
		return IRecipeHolderType.create(type.get());
	}

	private static <T extends Recipe<?>>
	IRecipeHolderType<T> createManual(Identifier uid)
	{
		return IRecipeHolderType.create(uid);
	}
}
