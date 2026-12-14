/*
 * BluSunrize
 * Copyright (c) 2020
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 *
 */

package blusunrize.immersiveengineering.common.util;

import blusunrize.immersiveengineering.common.crafting.fluidaware.TurnAndCopyRecipe;
import blusunrize.immersiveengineering.common.crafting.serializers.CodecRecipeSerializer;
import com.google.common.base.Suppliers;
import blusunrize.immersiveengineering.api.crafting.IERecipeSerializer;
import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.crafting.*;
import blusunrize.immersiveengineering.api.energy.GeneratorFuel;
import blusunrize.immersiveengineering.api.energy.ThermoelectricSource;
import blusunrize.immersiveengineering.api.energy.WindmillBiome;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.common.crafting.*;
import blusunrize.immersiveengineering.common.crafting.fluidaware.BasicShapedRecipe;
import blusunrize.immersiveengineering.common.crafting.fluidaware.ShapelessFluidAwareRecipe;
import blusunrize.immersiveengineering.common.crafting.serializers.*;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;

import java.util.function.Function;
import java.util.function.Supplier;

public class RecipeSerializers
{
	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(
			BuiltInRegistries.RECIPE_SERIALIZER, ImmersiveEngineering.MODID
	);

	public static final Supplier<RecipeSerializer<SpeedloaderLoadRecipe>> SPEEDLOADER_LOAD = registerCodec("crafting_special_speedloader_load", special(SpeedloaderLoadRecipe::new)
	);
	public static final Supplier<RecipeSerializer<FlareBulletColorRecipe>> FLARE_BULLET_COLOR = registerCodec("crafting_special_flare_bullet_color", special(FlareBulletColorRecipe::new)
	);
	public static final Supplier<RecipeSerializer<PotionBulletFillRecipe>> POTION_BULLET_FILL = registerCodec("crafting_special_potion_bullet_fill", special(PotionBulletFillRecipe::new)
	);
	public static final Supplier<RecipeSerializer<JerrycanRefillRecipe>> JERRYCAN_REFILL = registerCodec("crafting_special_jerrycan_refill", special(JerrycanRefillRecipe::new)
	);
	public static final Supplier<RecipeSerializer<PowerpackRecipe>> POWERPACK_SERIALIZER = registerCodec("powerpack", special(PowerpackRecipe::new)
	);
	public static final Supplier<RecipeSerializer<LazyShapelessRecipe>> HAMMER_CRUSHING_SERIALIZER = RECIPE_SERIALIZERS.register(
			"hammer_crushing", () -> new HammerCrushingRecipeSerializer().vanilla()
	);
	public static final Supplier<RecipeSerializer<EarmuffsRecipe>> EARMUFF_SERIALIZER = registerCodec("earmuffs", special(EarmuffsRecipe::new)
	);
	public static final Supplier<RecipeSerializer<RGBColourationRecipe>> RGB_SERIALIZER = registerCodec("rgb", RGBRecipeSerializer::new);
	public static final Supplier<RecipeSerializer<TurnAndCopyRecipe>> TURN_AND_COPY_SERIALIZER = registerCodec("turn_and_copy", TurnAndCopyRecipeSerializer::new);
	public static final Supplier<RecipeSerializer<RevolverAssemblyRecipe>> REVOLVER_ASSEMBLY_SERIALIZER = registerCodec("revolver_assembly", RevolverAssemblyRecipeSerializer::new);
	public static final Supplier<RecipeSerializer<RevolverCycleRecipe>> REVOLVER_CYCLE_SERIALIZER = registerCodec("revolver_cycle", special(RevolverCycleRecipe::new)
	);
	public static final Supplier<RecipeSerializer<IERepairItemRecipe>> IE_REPAIR_SERIALIZER = registerCodec("ie_item_repair", special(IERepairItemRecipe::new)
	);
	public static final Supplier<RecipeSerializer<ShaderBagRecipe>> SHADER_BAG_SERIALIZER = registerCodec("shader_bag", special(ShaderBagRecipe::new)
	);
	public static final Supplier<RecipeSerializer<DamageToolRecipe>> DAMAGE_TOOL_SERIALIZER = registerCodec("damage_tool", DamageToolRecipeSerializer::new);
	public static final Supplier<RecipeSerializer<BasicShapedRecipe>> IE_SHAPED_SERIALIZER = registerCodec("shaped_fluid", () -> new WrappingRecipeSerializer<>(
					net.minecraft.world.item.crafting.ShapedRecipe.SERIALIZER, BasicShapedRecipe::toVanilla, BasicShapedRecipe::new
			)
	);
	public static final Supplier<RecipeSerializer<ShapelessFluidAwareRecipe>> IE_SHAPELESS_SERIALIZER = registerCodec("shapeless_fluid", () -> new WrappingRecipeSerializer<>(
					net.minecraft.world.item.crafting.ShapelessRecipe.SERIALIZER, ShapelessFluidAwareRecipe::toVanilla, ShapelessFluidAwareRecipe::new
			)
	);
	public static final Supplier<RecipeSerializer<INoContainersRecipe>> NO_CONTAINER_SERIALIZER = registerCodec("no_container_item", NoContainerSerializer::new);

	static
	{
		AlloyRecipe.SERIALIZER = registerIE(
				"alloy", AlloyRecipeSerializer::new
		);
		BlastFurnaceRecipe.SERIALIZER = registerIE(
				"blast_furnace", BlastFurnaceRecipeSerializer::new
		);
		BlastFurnaceFuel.SERIALIZER = registerIE(
				"blast_furnace_fuel", BlastFurnaceFuelSerializer::new
		);
		CokeOvenRecipe.SERIALIZER = registerIE(
				"coke_oven", CokeOvenRecipeSerializer::new
		);
		ClocheRecipe.SERIALIZER = registerIE(
				"cloche", ClocheRecipeSerializer::new
		);
		ClocheFertilizer.SERIALIZER = registerIE(
				"fertilizer", ClocheFertilizerSerializer::new
		);
		BlueprintCraftingRecipe.SERIALIZER = registerIE(
				"blueprint", BlueprintCraftingRecipeSerializer::new
		);
		MetalPressRecipe.SERIALIZER = registerIE(
				"metal_press", MetalPressRecipeSerializer::new
		);
		ArcFurnaceRecipe.SERIALIZER = registerIE(
				"arc_furnace", ArcFurnaceRecipeSerializer::new
		);
		BottlingMachineRecipe.SERIALIZER = registerIE(
				"bottling_machine", BottlingMachineRecipeSerializer::new
		);
		CrusherRecipe.SERIALIZER = registerIE(
				"crusher", CrusherRecipeSerializer::new
		);
		SawmillRecipe.SERIALIZER = registerIE(
				"sawmill", SawmillRecipeSerializer::new
		);
		FermenterRecipe.SERIALIZER = registerIE(
				"fermenter", FermenterRecipeSerializer::new
		);
		SqueezerRecipe.SERIALIZER = registerIE(
				"squeezer", SqueezerRecipeSerializer::new
		);
		RefineryRecipe.SERIALIZER = registerIE(
				"refinery", RefineryRecipeSerializer::new
		);
		MixerRecipe.SERIALIZER = registerIE(
				"mixer", MixerRecipeSerializer::new
		);
		MineralMix.SERIALIZER = registerIE(
				"mineral_mix", MineralMixSerializer::new
		);
		GeneratorFuel.SERIALIZER = registerIE(
				"generator_fuel", GeneratorFuelSerializer::new
		);
		ThermoelectricSource.SERIALIZER = registerIE(
				"thermoelectric_source", ThermoelectricSourceSerializer::new
		);
		WindmillBiome.SERIALIZER = registerIE(
				"windmill_biome", WindmillBiomeSerializer::new
		);
		GeneratedListRecipe.SERIALIZER = registerIE(
				"generated_list", GeneratedListSerializer::new
		);
	}

	private static <T extends Recipe<?>> Supplier<SimpleRecipeSerializer<T>> special(Supplier<T> create)
	{
		return () -> new SimpleRecipeSerializer<>(create);
	}

	private static <T extends Recipe<?>> Supplier<SimpleRecipeSerializer<T>> special(Function<CraftingBookCategory, T> create)
	{
		return special(() -> create.apply(CraftingBookCategory.MISC));
	}

	private static <R extends Recipe<?>> Supplier<RecipeSerializer<R>> registerCodec(String name, Supplier<? extends CodecRecipeSerializer<R>> make)
	{
		return RECIPE_SERIALIZERS.register(name, () -> make.get().vanilla());
	}

	private static <R extends Recipe<?>> IERecipeSerializer.Holder<R> registerIE(String name, Supplier<? extends IERecipeSerializer<R>> make)
	{
		Supplier<IERecipeSerializer<R>> ieSerializer = Suppliers.memoize(make::get);
		Supplier<RecipeSerializer<R>> registered = RECIPE_SERIALIZERS.register(name, () -> ieSerializer.get().vanilla());
		return new IERecipeSerializer.Holder<>(ieSerializer, registered);
	}
}
