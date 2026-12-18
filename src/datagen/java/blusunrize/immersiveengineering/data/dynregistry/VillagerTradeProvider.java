/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.data.dynregistry;

import blusunrize.immersiveengineering.api.EnumMetals;
import blusunrize.immersiveengineering.api.IEApiDataComponents;
import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.api.wires.WireType;
import blusunrize.immersiveengineering.common.blocks.metal.MetalScaffoldingType;
import blusunrize.immersiveengineering.common.blocks.wooden.TreatedWoodStyles;
import blusunrize.immersiveengineering.common.items.bullets.IEBullets;
import blusunrize.immersiveengineering.common.register.IEBannerPatterns;
import blusunrize.immersiveengineering.common.register.IEBlocks.*;
import blusunrize.immersiveengineering.common.register.IEItems;
import blusunrize.immersiveengineering.common.register.IEItems.Ingredients;
import blusunrize.immersiveengineering.common.register.IEItems.Tools;
import blusunrize.immersiveengineering.common.util.loot.OreveinMapLootFunction;
import blusunrize.immersiveengineering.common.util.loot.RandomItemLootFunction;
import blusunrize.immersiveengineering.common.util.loot.RevolverperkLootFunction;
import blusunrize.immersiveengineering.common.world.Villages;
import blusunrize.immersiveengineering.api.tool.conveyor.ConveyorHandler;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.BasicConveyor;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.*;

/**
 * 26.1: villager trades are data driven. Port of the old trade listings of {@link Villages}.
 */
public class VillagerTradeProvider
{
	private static final float DEFAULT_MULTIPLIER = 0.05f;
	private static final Map<Identifier, Map<Integer, List<ResourceKey<VillagerTrade>>>> TRADES = new LinkedHashMap<>();

	private final BootstrapContext<VillagerTrade> context;
	private Identifier profession;
	private int level;

	private VillagerTradeProvider(BootstrapContext<VillagerTrade> context)
	{
		this.context = context;
	}

	public static void bootstrapTrades(BootstrapContext<VillagerTrade> context)
	{
		// bootstrap can run more than once
		TRADES.clear();
		new VillagerTradeProvider(context).registerAll();
	}

	public static void bootstrapTradeSets(BootstrapContext<TradeSet> context)
	{
		var trades = context.lookup(Registries.VILLAGER_TRADE);
		TRADES.forEach((profession, levels) -> levels.forEach((level, keys) -> {
			Identifier setName = profession.withSuffix("/level_"+level);
			context.register(ResourceKey.create(Registries.TRADE_SET, setName), new TradeSet(
					HolderSet.direct(keys.stream().map(trades::getOrThrow).toList()),
					ConstantValue.exactly(2), false,
					Optional.of(setName.withPrefix("trade_set/"))
			));
		}));
	}

	private void registerAll()
	{
		/* Structural Engineer
		 * Sells various construction materials
		 */
		profession = Villages.ENGINEER;
		level(1);
		sellForOne(WoodenDecoration.TREATED_WOOD.get(TreatedWoodStyles.HORIZONTAL), 6, 16, 2);
		buyForOne(WoodenDecoration.TREATED_SCAFFOLDING, 6, 16, 1);
		sellForOne(Cloth.BALLOON, 2, 12, 2);
		level(2);
		buyForOne(MetalDecoration.STEEL_SCAFFOLDING.get(MetalScaffoldingType.STANDARD), 4, 12, 5);
		buyForOne(MetalDecoration.STEEL_CATWALK, 4, 12, 5);
		buyForOne(MetalDecoration.ALU_SCAFFOLDING.get(MetalScaffoldingType.STANDARD), 4, 12, 5);
		buyForOne(MetalDecoration.ALU_CATWALK, 4, 12, 5);
		level(3);
		register("structure_rope", new VillagerTrade(
				new TradeCost(Connectors.CONNECTOR_STRUCTURAL, 1), Optional.of(new TradeCost(IEItems.Misc.WIRE_COILS.get(WireType.STRUCTURE_ROPE), 1)),
				template(Items.EMERALD, 1), 16, 20, DEFAULT_MULTIPLIER, Optional.empty(), List.of()
		));
		sellForOne(StoneDecoration.CONCRETE, 6, 12, 15);
		buyForOne(StoneDecoration.CONCRETE_LEADED, 4, 16, 10);
		level(4);
		sellForOne(StoneDecoration.INSULATING_GLASS, 4, 16, 30);
		sellForOne(StoneDecoration.CLINKER_BRICK, 8, 16, 10);
		oreveinMap("orevein_map");
		level(5);
		sellForOne(StoneDecoration.DUROPLAST, 4, 16, 30);
		oreveinMap("orevein_map");

		/* Machinist
		 * Sells components, engineering blocks, and tool-heads
		 */
		profession = Villages.MACHINIST;
		level(1);
		sellForOne(Ingredients.COAL_COKE, 8, 16, 2);
		buyForMany(Tools.HAMMER, 1, 4, 5, DEFAULT_MULTIPLIER);
		buyForMany("blueprint_components", blueprint("components"), 4, 3, 5, 0.2f);
		level(2);
		sellForOne(Items.COPPER_INGOT, 4, 12, 10);
		buyForMany(Ingredients.COMPONENT_IRON, 2, 12, 5, DEFAULT_MULTIPLIER);
		buyForMany(WoodenDecoration.BASIC_ENGINEERING, 4, 12, 5, DEFAULT_MULTIPLIER);
		level(3);
		sellForOne(IEItems.Metals.INGOTS.get(EnumMetals.STEEL), 3, 12, 20);
		buyForMany(Ingredients.COMPONENT_STEEL, 3, 12, 10, DEFAULT_MULTIPLIER);
		buyForMany(MetalDecoration.ENGINEERING_LIGHT, 4, 12, 10, DEFAULT_MULTIPLIER);
		buyForMany(MetalDevices.FLUID_PIPE, 2, 12, 10, DEFAULT_MULTIPLIER);
		level(4);
		buyForMany(MetalDecoration.ENGINEERING_HEAVY, 5, 12, 15, DEFAULT_MULTIPLIER);
		buyForMany(ConveyorHandler.getBlock(BasicConveyor.TYPE), 2, 12, 15, DEFAULT_MULTIPLIER);
		sellForMany(MetalDecoration.GENERATOR, 4, 12, 30);
		sellForMany(MetalDecoration.RADIATOR, 4, 12, 30);
		level(5);
		buyForMany(Tools.DRILLHEAD_STEEL, 24, 3, 30, 0.2f);
		buyForMany(Tools.GRINDINGDISK, 24, 3, 30, 0.2f);

		/* Electrician
		 * Sells wires, components and the faraday suit
		 */
		profession = Villages.ELECTRICIAN;
		level(1);
		buyForOne(Ingredients.WIRE_COPPER, 4, 16, 2);
		sellForOne(IEItems.Misc.WIRE_COILS.get(WireType.COPPER), 2, 16, 1);
		buyForMany(Tools.WIRECUTTER, 2, 12, 1, 0.2f);
		level(2);
		sellForOne(Ingredients.WIRE_ELECTRUM, 6, 12, 10);
		sellForOne(Ingredients.WIRE_ALUMINUM, 6, 12, 10);
		buyForMany(MetalDevices.ELECTRIC_LANTERN, 4, 12, 5, DEFAULT_MULTIPLIER);
		level(3);
		buyForMany(IEItems.Misc.FARADAY_SUIT.get(ArmorType.BOOTS), 4, 3, 15, 0.2f);
		buyForMany(IEItems.Misc.FARADAY_SUIT.get(ArmorType.HELMET), 5, 3, 15, 0.2f);
		buyForMany(IEItems.Misc.FARADAY_SUIT.get(ArmorType.CHESTPLATE), 9, 3, 15, 0.2f);
		buyForMany(IEItems.Misc.FARADAY_SUIT.get(ArmorType.LEGGINGS), 7, 3, 15, 0.2f);
		level(4);
		sellForOne(Ingredients.LIGHT_BULB, 3, 12, 30);
		buyForMany(Ingredients.COMPONENT_ELECTRONIC, 4, 16, 15, DEFAULT_MULTIPLIER);
		sellForMany(IEItems.Misc.FLUORESCENT_TUBE, 16, 8, 30);
		level(5);
		buyForMany(Ingredients.ELECTRON_TUBE, 8, 12, 30, DEFAULT_MULTIPLIER);
		buyForMany(MetalDevices.TESLA_COIL, 24, 12, 30, DEFAULT_MULTIPLIER);

		/* Outfitter
		 * Sells Shaderbags and purchases cosmetic material
		 */
		profession = Villages.OUTFITTER;
		level(1);
		sellForOne(Ingredients.HEMP_FABRIC, 8, 16, 2);
		register("dyes", new VillagerTrade(
				new TradeCost(Items.EMERALD, 1), Optional.empty(), template(Items.WHITE_DYE, 4), 16, 1, DEFAULT_MULTIPLIER,
				Optional.empty(), List.of(randomItem(
						Items.WHITE_DYE, Items.ORANGE_DYE, Items.MAGENTA_DYE, Items.LIGHT_BLUE_DYE,
						Items.YELLOW_DYE, Items.LIME_DYE, Items.PINK_DYE, Items.GRAY_DYE,
						Items.LIGHT_GRAY_DYE, Items.CYAN_DYE, Items.PURPLE_DYE, Items.BLUE_DYE,
						Items.BROWN_DYE, Items.GREEN_DYE, Items.RED_DYE, Items.BLACK_DYE
				))
		));
		level(2);
		for(var banner : List.of(IEBannerPatterns.BEVELS, IEBannerPatterns.TREATED_WOOD, IEBannerPatterns.ORNATE))
			register("banner_"+banner.name(), new VillagerTrade(
					new TradeCost(banner.item(), 1), Optional.empty(), template(Items.EMERALD, 2), 12, 10, DEFAULT_MULTIPLIER,
					Optional.empty(), List.of()
			));
		buyForMany(IEItems.Misc.SHADER_BAG.get(Rarity.COMMON), 4, 12, 5, DEFAULT_MULTIPLIER);
		level(3);
		sellForOne(IEItems.Metals.DUSTS.get(EnumMetals.SILVER), 3, 12, 20);
		buyForMany(IEItems.Misc.SHADER_BAG.get(Rarity.UNCOMMON), 8, 12, 10, DEFAULT_MULTIPLIER);
		level(4);
		sellForOne(IEItems.Metals.DUSTS.get(EnumMetals.GOLD), 3, 12, 30);
		buyForMany(IEItems.Misc.SHADER_BAG.get(Rarity.RARE), 12, 8, 15, DEFAULT_MULTIPLIER);
		level(5);
		sellForOne(Items.LAPIS_LAZULI, 3, 12, 30);
		buyForMany(IEItems.Misc.SHADER_BAG.get(Rarity.EPIC), 16, 3, 30, 0.2f);

		/* Gunsmith
		 * Sells ammunition, blueprints and revolver parts
		 */
		profession = Villages.GUNSMITH;
		level(1);
		sellForOne(Items.GUNPOWDER, 4, 12, 2);
		buyForMany(WoodenDevices.GUNPOWDER_BARREL, 3, 16, 1, DEFAULT_MULTIPLIER);
		buyForMany("blueprint_bullet", blueprint("bullet"), 4, 3, 5, 0.2f);
		level(2);
		sellForMany(Blocks.TARGET, 2, 12, 10);
		bullets(IEBullets.CASULL, Ingredients.EMPTY_CASING, 4, 5);
		bullets(IEBullets.SILVER, Ingredients.EMPTY_CASING, 4, 5);
		bullets(IEBullets.BUCKSHOT, Ingredients.EMPTY_SHELL, 4, 5);
		level(3);
		buyForMany("blueprint_special_bullet", blueprint("specialBullet"), 12, 3, 20, 0.2f);
		sellForOne(Ingredients.EMPTY_CASING, 8, 16, 20);
		sellForOne(Ingredients.EMPTY_SHELL, 8, 16, 20);
		revolverPieces();
		level(4);
		bullets(IEBullets.HIGH_EXPLOSIVE, Ingredients.EMPTY_CASING, 2, 15);
		bullets(IEBullets.FLARE, Ingredients.EMPTY_SHELL, 2, 15);
		revolverPieces();
		level(5);
		revolverPieces();
	}

	private void level(int level)
	{
		this.level = level;
	}

	private void register(String name, VillagerTrade trade)
	{
		var key = ResourceKey.create(
				Registries.VILLAGER_TRADE, profession.withSuffix("/"+level+"/"+name)
		);
		context.register(key, trade);
		TRADES.computeIfAbsent(profession, $ -> new TreeMap<>()).computeIfAbsent(level, $ -> new ArrayList<>()).add(key);
	}

	private static String name(ItemLike item)
	{
		return item.asItem().builtInRegistryHolder().key().identifier().getPath();
	}

	private static ItemStackTemplate template(ItemLike item, int count)
	{
		return new ItemStackTemplate(item.asItem(), count);
	}

	private static ItemStackTemplate blueprint(String type)
	{
		return new ItemStackTemplate(
				IEItems.Misc.BLUEPRINT.asItem().builtInRegistryHolder(), 1,
				DataComponentPatch.builder().set(IEApiDataComponents.BLUEPRINT_TYPE.get(), type).build()
		);
	}

	private static LootItemFunction randomItem(ItemLike... items)
	{
		return new RandomItemLootFunction(
				List.of(), HolderSet.direct(Arrays.stream(items).map(i -> i.asItem().builtInRegistryHolder()).toList())
		);
	}

	// the villager buys "count" items for one emerald
	private void sellForOne(ItemLike item, int count, int maxUses, int xp)
	{
		register(name(item)+"_emerald", new VillagerTrade(
				new TradeCost(item, count), Optional.empty(), template(Items.EMERALD, 1), maxUses, xp, DEFAULT_MULTIPLIER,
				Optional.empty(), List.of()
		));
	}

	// the villager buys one item for "price" emeralds
	private void sellForMany(ItemLike item, int price, int maxUses, int xp)
	{
		register(name(item)+"_emeralds", new VillagerTrade(
				new TradeCost(item, 1), Optional.empty(), template(Items.EMERALD, price), maxUses, xp, DEFAULT_MULTIPLIER,
				Optional.empty(), List.of()
		));
	}

	// the villager sells "count" items for one emerald
	private void buyForOne(ItemLike item, int count, int maxUses, int xp)
	{
		register("emerald_"+name(item), new VillagerTrade(
				new TradeCost(Items.EMERALD, 1), Optional.empty(), template(item, count), maxUses, xp, DEFAULT_MULTIPLIER,
				Optional.empty(), List.of()
		));
	}

	// the villager sells one item for "price" emeralds
	private void buyForMany(ItemLike item, int price, int maxUses, int xp, float multiplier)
	{
		buyForMany("emeralds_"+name(item), template(item, 1), price, maxUses, xp, multiplier);
	}

	private void buyForMany(String name, ItemStackTemplate item, int price, int maxUses, int xp, float multiplier)
	{
		register(name, new VillagerTrade(
				new TradeCost(Items.EMERALD, price), Optional.empty(), item, maxUses, xp, multiplier,
				Optional.empty(), List.of()
		));
	}

	private void bullets(Identifier bullet, ItemLike casing, int count, int xp)
	{
		Item bulletItem = BulletHandler.getBulletItem(bullet);
		register("bullet_"+bullet.getPath(), new VillagerTrade(
				new TradeCost(Items.EMERALD, 2), Optional.of(new TradeCost(casing, count)), template(bulletItem, count),
				12, xp, DEFAULT_MULTIPLIER, Optional.empty(), List.of()
		));
	}

	private void oreveinMap(String name)
	{
		// uses an internal counter so the trade can appear twice on level 4 & 5, as it did before
		register(name, new VillagerTrade(
				new TradeCost(Items.EMERALD, UniformGenerator.between(8, 15)), Optional.of(new TradeCost(Items.COMPASS, 1)),
				template(Items.MAP, 1), 1, 30, 0.5f, Optional.empty(), List.of(
						new OreveinMapLootFunction(List.of())
				)
		));
	}

	private void revolverPieces()
	{
		// 26.1: the price can't depend on the generated perks anymore, it is now random in the old range
		for(ItemLike part : List.of(Ingredients.GUNPART_BARREL, Ingredients.GUNPART_DRUM, Ingredients.GUNPART_HAMMER))
			register("emeralds_"+name(part), new VillagerTrade(
					new TradeCost(Items.EMERALD, UniformGenerator.between(5, 19)), Optional.empty(), template(part, 1),
					1, 45, 0.25f, Optional.empty(), List.of(RevolverperkLootFunction.builder().build())
			));
	}
}
