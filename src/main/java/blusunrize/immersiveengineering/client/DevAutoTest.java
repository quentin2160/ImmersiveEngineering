/*
 * BluSunrize
 * Copyright (c) 2026
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package blusunrize.immersiveengineering.client;

import blusunrize.immersiveengineering.common.util.IELogger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Development helper for the 26.1 port: runs a simple script of client actions (commands, block interactions,
 * screenshots) once a world is loaded. Enabled with -Die.autoTest=path/to/script
 * <p>
 * Script lines: wait N | cmd COMMAND | use X Y Z [FACE] | hammer FORMED_BLOCK X1 Y1 Z1 X2 Y2 Z2 | shot NAME | close | slot N | quit
 */
public class DevAutoTest
{
	private static final Deque<String> SCRIPT = new ArrayDeque<>();
	private static int waitTicks = 0;
	private static boolean started = false;
	// state of a running "hammer" scan
	private static Deque<BlockHitResult> hammerQueue = null;
	private static String hammerTarget = null;
	private static List<BlockPos> hammerBox = null;
	private static BlockHitResult lastHammer = null;
	private static int hammerDelay = 0;
	// boxes that receive energy every tick (on all sides of all blocks)
	private static Object[] MINING = null;
	private static final List<BlockPos[]> POWER_BOXES = new java.util.concurrent.CopyOnWriteArrayList<>();

	public static void init()
	{
		String script = System.getProperty("ie.autoTest");
		if(script==null)
			return;
		try
		{
			for(String line : Files.readAllLines(Path.of(script)))
				if(!line.isBlank()&&!line.startsWith("#"))
					SCRIPT.add(line.trim());
		} catch(IOException e)
		{
			throw new RuntimeException(e);
		}
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, ev -> tick());
	}

	private static void tick()
	{
		Minecraft mc = Minecraft.getInstance();
		if(mc.player==null||mc.level==null||mc.gameMode==null)
			return;
		if(!started)
		{
			started = true;
			waitTicks = 100;
		}
		if(!POWER_BOXES.isEmpty()&&mc.getSingleplayerServer()!=null)
		{
			MinecraftServer server = mc.getSingleplayerServer();
			server.execute(() -> {
				for(BlockPos[] box : POWER_BOXES)
					for(BlockPos p : BlockPos.betweenClosed(box[0], box[1]))
						for(Direction d : Direction.values())
						{
							var energy = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, p, d);
							if(energy!=null)
								try(var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot())
								{
									energy.insert(4096, tx);
									tx.commit();
								}
						}
			});
		}
		if(MINING!=null)
		{
			BlockPos pos = (BlockPos)MINING[0];
			int left = (Integer)MINING[1];
			if(left <= 0||mc.level.getBlockState(pos).isAir())
			{
				log("mine "+pos.toShortString()+": "+(mc.level.getBlockState(pos).isAir()?"broken with "+left+" ticks left": "NOT broken")+", tool "+mc.player.getMainHandItem());
				mc.gameMode.stopDestroyBlock();
				MINING = null;
			}
			else
			{
				mc.gameMode.continueDestroyBlock(pos, (Direction)MINING[2]);
				MINING[1] = left-1;
			}
			return;
		}
		if(hammerQueue!=null&&hammerDelay > 0)
		{
			hammerDelay--;
			return;
		}
		if(hammerQueue!=null)
		{
			boolean formed = hammerBox.stream().anyMatch(
					p -> BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(p).getBlock()).getPath().equals(hammerTarget)
			);
			if(formed||(hammerQueue.isEmpty()&&lastHammer==null))
			{
				log("hammer "+hammerTarget+": "+(formed?"formed": "NOT formed"));
				hammerQueue = null;
				waitTicks = 20;
			}
			else
			{
				if(lastHammer==null)
				{
					// first tick: stand right in front of the clicked face so that the interaction is in reach
					lastHammer = hammerQueue.poll();
					Vec3 stand = Vec3.atBottomCenterOf(lastHammer.getBlockPos().relative(lastHammer.getDirection(), 2));
					// move client-side only: a server teleport makes the server ignore interactions until the client
					// confirms it
					mc.player.setPos(stand);
					return;
				}
				// second tick: use the hammer
				BlockHitResult hit = lastHammer;
				lastHammer = null;
				mc.player.setPos(Vec3.atBottomCenterOf(hit.getBlockPos().relative(hit.getDirection(), 2)));
				var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
				if(result!=net.minecraft.world.InteractionResult.PASS)
					log("hammer use "+hit.getBlockPos().toShortString()+" "+hit.getDirection()+" from "+mc.player.position()+": "+result);
				if(mc.screen!=null)
					mc.player.closeContainer();
			}
			return;
		}
		if(waitTicks > 0)
		{
			waitTicks--;
			return;
		}
		String line = SCRIPT.poll();
		if(line==null)
			return;
		log(line);
		String[] parts = line.split(" ");
		try
		{
			switch(parts[0])
			{
				case "wait" -> waitTicks = Integer.parseInt(parts[1]);
				case "cmd" -> runCommand(mc, line.substring(4));
				case "use" -> use(mc, pos(parts, 1), parts.length > 4?Direction.byName(parts[4]): Direction.UP);
				case "hammer" ->
				{
					hammerTarget = parts[1];
					BlockPos a = pos(parts, 2), b = pos(parts, 5);
					// only click the trigger of the multiblock being formed (others may e.g. rotate conveyors)
					var targetMb = blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.getByUniqueName(
							blusunrize.immersiveengineering.api.IEApi.ieLoc("multiblocks/"+(parts.length > 8?parts[8]: parts[1]))
					);
					hammerQueue = new ArrayDeque<>();
					List<BlockPos> box = new java.util.ArrayList<>();
					for(BlockPos p : BlockPos.betweenClosed(a, b))
						if(!mc.level.getBlockState(p).isAir())
						{
							box.add(p.immutable());
							// only click where some multiblock has its trigger, other clicks may rotate blocks
							for(Direction d : Direction.Plane.HORIZONTAL)
								if(targetMb!=null?targetMb.isBlockTrigger(mc.level.getBlockState(p), d, mc.level):
										blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.getMultiblocks().stream()
												.anyMatch(mb -> mb.isBlockTrigger(mc.level.getBlockState(p), d, mc.level)))
									hammerQueue.add(hit(p.immutable(), d));
						}
					hammerBox = box;
					// teleport close first: big client-side jumps are rejected by the server
					if(!hammerQueue.isEmpty())
					{
						Vec3 stand = Vec3.atBottomCenterOf(hammerQueue.peek().getBlockPos().relative(hammerQueue.peek().getDirection(), 2));
						runCommand(mc, String.format(java.util.Locale.ROOT, "tp @s %.2f %.2f %.2f", stand.x, stand.y, stand.z));
						hammerDelay = 20;
					}
				}
				case "dump" ->
				{
					BlockPos pos = pos(parts, 1);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var be = server.overworld().getBlockEntity(pos);
						StringBuilder out = new StringBuilder("dump "+pos.toShortString()+": ");
						if(be instanceof net.minecraft.world.Container container)
							for(int i = 0; i < container.getContainerSize(); i++)
								if(!container.getItem(i).isEmpty())
									out.append(container.getItem(i)).append("; ");
						var items = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, pos, null);
						if(items!=null&&!(be instanceof net.minecraft.world.Container))
							for(int i = 0; i < items.size(); i++)
								if(!items.getResource(i).isEmpty())
									out.append(items.getResource(i)).append(" x").append(items.getAmountAsLong(i)).append("; ");
						var fluids = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, pos, null);
						if(fluids!=null)
							for(int i = 0; i < fluids.size(); i++)
								out.append("tank").append(i).append("=").append(fluids.getResource(i)).append(" ").append(fluids.getAmountAsLong(i)).append("mB; ");
						var energy = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Energy.BLOCK, pos, null);
						if(energy!=null)
							out.append("energy=").append(energy.getAmountAsLong()).append("/").append(energy.getCapacityAsLong()).append("; ");
						if(be!=null&&parts.length > 4&&parts[4].equals("nbt"))
							out.append(" nbt=").append(be.saveWithoutMetadata(server.registryAccess()));
						log(out+(be==null?"no block entity": ""));
					});
				}
				case "entities" ->
				{
					BlockPos a = pos(parts, 1), b = pos(parts, 4);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> log("entities: "+server.overworld().getEntities(
							(net.minecraft.world.entity.Entity)null, new net.minecraft.world.phys.AABB(Vec3.atLowerCornerOf(a), Vec3.atLowerCornerOf(b)), e -> true
					).stream().map(e -> e instanceof net.minecraft.world.entity.LivingEntity l?e+" hp="+l.getHealth(): e.toString()).toList()));
				}
				case "mbcheck" ->
				{
					// compare an unrotated template placed at the given origin with the multiblock definition
					BlockPos origin = pos(parts, 2);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var level = server.overworld();
						var mb = (blusunrize.immersiveengineering.api.multiblocks.TemplateMultiblock)blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.getByUniqueName(
								blusunrize.immersiveengineering.api.IEApi.ieLoc("multiblocks/"+parts[1])
						);
						int bad = 0;
						for(var info : mb.getStructure(level))
						{
							BlockPos here = origin.offset(info.pos());
							var found = level.getBlockState(here);
							var result = blusunrize.immersiveengineering.api.multiblocks.BlockMatcher.matches(info.state(), found, level, here);
							if(!result.isAllow())
							{
								bad++;
								log("mbcheck "+parts[1]+" mismatch at "+info.pos().toShortString()+": expected "+info.state()+" found "+found);
							}
						}
						log("mbcheck "+parts[1]+": "+bad+" mismatches, trigger state "+mb.getTemplate(level).triggerState());
					});
				}
				case "mbform" ->
				{
					BlockPos trigger = pos(parts, 2);
					Direction face = Direction.byName(parts[5]);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var level = server.overworld();
						var mb = blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.getByUniqueName(
								blusunrize.immersiveengineering.api.IEApi.ieLoc("multiblocks/"+parts[1])
						);
						log("mbform "+parts[1]+": trigger="+mb.isBlockTrigger(level.getBlockState(trigger), face, level)
								+" state="+level.getBlockState(trigger));
						log("mbform "+parts[1]+": create="+mb.createStructure(level, trigger, face, null));
					});
				}
				case "mbauto" ->
				{
					// mbauto NAME X Y Z: place the multiblock template at X Y Z, then form it at any valid trigger
					BlockPos origin = pos(parts, 2);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var level = server.overworld();
						var id = blusunrize.immersiveengineering.api.IEApi.ieLoc("multiblocks/"+parts[1]);
						// optional: other template name, and "noplace" to only form inside an already placed template
						var templateId = parts.length > 5?blusunrize.immersiveengineering.api.IEApi.ieLoc("multiblocks/"+parts[5]): id;
						var template = level.getStructureManager().get(templateId).orElseThrow();
						if(!(parts.length > 6&&parts[6].equals("noplace")))
							template.placeInWorld(
								level, origin, origin,
								new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
								level.getRandom(), 2
						);
						var mb = blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.getByUniqueName(id);
						var size = template.getSize();
						for(BlockPos p : BlockPos.betweenClosed(origin, origin.offset(size.getX()-1, size.getY()-1, size.getZ()-1)))
							for(Direction d : Direction.Plane.HORIZONTAL)
								if(mb.isBlockTrigger(level.getBlockState(p), d, level)&&mb.createStructure(level, p.immutable(), d, null))
								{
									log("mbauto "+parts[1]+": formed at "+p.toShortString()+" "+d+", size "+size.toShortString());
									return;
								}
						log("mbauto "+parts[1]+": FAILED");
					});
				}
				case "fillbox" ->
				{
					// fillbox X1 Y1 Z1 X2 Y2 Z2 FLUID AMOUNT: insert into the first fluid handler in the box that accepts it
					BlockPos a = pos(parts, 1), b = pos(parts, 4);
					var fluid = BuiltInRegistries.FLUID.getValue(net.minecraft.resources.Identifier.parse(parts[7]));
					int amount = Integer.parseInt(parts[8]);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						for(BlockPos p : BlockPos.betweenClosed(a, b))
							for(Direction d : Direction.values())
							{
								var handler = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, p, d);
								if(handler==null)
									continue;
								try(var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot())
								{
									int inserted = handler.insert(net.neoforged.neoforge.transfer.fluid.FluidResource.of(fluid), amount, tx);
									if(inserted > 0)
									{
										tx.commit();
										log("fillbox: "+inserted+" "+parts[7]+" into "+p.toShortString()+" side "+d);
										return;
									}
								}
							}
						log("fillbox: nothing accepted "+parts[7]);
					});
				}
				case "menuset" ->
				{
					// menuset SLOT ITEM COUNT: put a stack into a slot of the open menu (server side)
					int slot = Integer.parseInt(parts[1]);
					var item = BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(parts[2]));
					int count = Integer.parseInt(parts[3]);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					UUID id = mc.player.getUUID();
					server.execute(() -> {
						ServerPlayer player = server.getPlayerList().getPlayer(id);
						player.containerMenu.getSlot(slot).set(new net.minecraft.world.item.ItemStack(item, count));
						player.containerMenu.broadcastChanges();
						log("menuset "+slot+" in "+player.containerMenu.getClass().getSimpleName()+": "+player.containerMenu.getSlot(slot).getItem());
					});
				}
				case "menudump" ->
				{
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					UUID id = mc.player.getUUID();
					server.execute(() -> {
						ServerPlayer player = server.getPlayerList().getPlayer(id);
						var menu = player.containerMenu;
						StringBuilder out = new StringBuilder("menudump "+menu.getClass().getSimpleName()+": ");
						for(int i = 0; i < menu.slots.size(); i++)
							if(!(menu.getSlot(i).container instanceof net.minecraft.world.entity.player.Inventory)&&!menu.getSlot(i).getItem().isEmpty())
								out.append(i).append("=").append(menu.getSlot(i).getItem()).append("; ");
						log(out.toString());
					});
				}
				case "offers" ->
				{
					// offers X1 Y1 Z1 X2 Y2 Z2: print the trades of all villagers in the box
					BlockPos a = pos(parts, 1), b = pos(parts, 4);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var box = new net.minecraft.world.phys.AABB(Vec3.atLowerCornerOf(a), Vec3.atLowerCornerOf(b).add(1, 1, 1));
						for(var villager : server.overworld().getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, box))
						{
							StringBuilder out = new StringBuilder("offers "+villager.getVillagerData().profession().getRegisteredName()+" L"+villager.getVillagerData().level()+": ");
							for(var offer : villager.getOffers())
								out.append(offer.getBaseCostA()).append(offer.getCostB().isEmpty()?"": " + "+offer.getCostB())
										.append(" -> ").append(offer.getResult()).append(offer.getResult().getComponentsPatch().isEmpty()?"": " "+offer.getResult().getComponentsPatch()).append("; ");
							log(out.toString());
						}
					});
				}
				case "itemcheck" ->
				{
					// itemcheck ITEM REPAIR_ITEM: enchanting/repair properties of an item
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var stack = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(parts[1])));
						var repair = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(parts[2])));
						var enchantments = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
						StringBuilder out = new StringBuilder("itemcheck "+parts[1]+": enchantable="+stack.get(net.minecraft.core.component.DataComponents.ENCHANTABLE)
								+" repairWith "+parts[2]+"="+stack.isValidRepairItem(repair)+" supports:");
						enchantments.listElements().forEach(e -> {
							if(stack.supportsEnchantment(e))
								out.append(" ").append(e.key().identifier().getPath()).append(stack.isPrimaryItemFor(e)?"*": "");
						});
						log(out.toString());
					});
				}
				case "headshot" ->
				{
					// headshot: mark all client-side living entities near the player like MessageBirthdayParty does
					for(var e : mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, mc.player.getBoundingBox().inflate(16)))
						e.getPersistentData().putBoolean("headshot", true);
				}
				case "holdsneak" -> mc.options.keyShift.setDown(true);
				case "camera" -> mc.options.setCameraType(net.minecraft.client.CameraType.values()[Integer.parseInt(parts[1])]);
				case "powerbox" -> POWER_BOXES.add(new BlockPos[]{pos(parts, 1), pos(parts, 4)});
				case "insertbox" ->
				{
					// insertbox X1 Y1 Z1 X2 Y2 Z2 ITEM COUNT: insert into the first handler in the box that accepts it
					BlockPos a = pos(parts, 1), b = pos(parts, 4);
					var item = BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(parts[7]));
					int count = Integer.parseInt(parts[8]);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						for(BlockPos p : BlockPos.betweenClosed(a, b))
							for(Direction d : Direction.values())
							{
								var handler = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, p, d);
								if(handler==null)
									continue;
								try(var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot())
								{
									int inserted = handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(item), count, tx);
									if(inserted > 0)
									{
										tx.commit();
										log("insertbox: "+inserted+" "+parts[7]+" into "+p.toShortString()+" side "+d);
										return;
									}
								}
							}
						log("insertbox: nothing accepted "+parts[7]);
					});
				}
				case "dumpbox" ->
				{
					BlockPos a = pos(parts, 1), b = pos(parts, 4);
					for(BlockPos p : BlockPos.betweenClosed(a, b))
						SCRIPT.addFirst("dump "+p.getX()+" "+p.getY()+" "+p.getZ()+(parts.length > 7?" "+parts[7]: ""));
				}
				case "insert" ->
				{
					// insert X Y Z ITEM COUNT [SIDE]
					BlockPos pos = pos(parts, 1);
					var item = BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(parts[4]));
					int count = Integer.parseInt(parts[5]);
					Direction side = parts.length > 6?Direction.byName(parts[6]): null;
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var handler = server.overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, pos, side);
						if(handler==null)
						{
							log("insert: no item handler at "+pos.toShortString());
							return;
						}
						try(var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot())
						{
							int inserted = handler.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(item), count, tx);
							tx.commit();
							log("insert: "+inserted+"/"+count+" "+parts[4]+" into "+pos.toShortString());
						}
					});
				}
				case "prep" ->
				{
					// prepare a ready-to-use tool in the main hand
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					UUID id = mc.player.getUUID();
					server.execute(() -> {
						ServerPlayer player = server.getPlayerList().getPlayer(id);
						net.minecraft.world.item.ItemStack stack;
						switch(parts[1])
						{
							case "revolver" ->
							{
								stack = new net.minecraft.world.item.ItemStack(blusunrize.immersiveengineering.common.register.IEItems.Weapons.REVOLVER);
								var bullets = net.minecraft.core.NonNullList.withSize(8, net.minecraft.world.item.ItemStack.EMPTY);
								for(int i = 0; i < 8; i++)
									bullets.set(i, blusunrize.immersiveengineering.api.tool.BulletHandler.getBulletStack(blusunrize.immersiveengineering.api.IEApi.ieLoc("casull")));
								blusunrize.immersiveengineering.common.register.IEItems.Weapons.REVOLVER.get().setBullets(stack, bullets, true);
							}
							case "drill" ->
							{
								stack = new net.minecraft.world.item.ItemStack(blusunrize.immersiveengineering.common.register.IEItems.Tools.DRILL);
								blusunrize.immersiveengineering.common.items.DrillItem.setHeadStatic(stack, new net.minecraft.world.item.ItemStack(blusunrize.immersiveengineering.common.register.IEItems.Tools.DRILLHEAD_IRON));
								stack.set(blusunrize.immersiveengineering.common.register.IEDataComponents.GENERIC_FLUID, net.neoforged.neoforge.fluids.SimpleFluidContent.copyOf(
										new net.neoforged.neoforge.fluids.FluidStack(blusunrize.immersiveengineering.common.register.IEFluids.BIODIESEL.getStill(), 2000)
								));
							}
							case "chemthrower" ->
							{
								stack = new net.minecraft.world.item.ItemStack(blusunrize.immersiveengineering.common.register.IEItems.Weapons.CHEMTHROWER);
								stack.set(blusunrize.immersiveengineering.common.register.IEDataComponents.GENERIC_FLUID, net.neoforged.neoforge.fluids.SimpleFluidContent.copyOf(
										new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 2000)
								));
							}
							case "railgun" ->
							{
								stack = new net.minecraft.world.item.ItemStack(blusunrize.immersiveengineering.common.register.IEItems.Weapons.RAILGUN);
								stack.set(blusunrize.immersiveengineering.common.register.IEDataComponents.GENERIC_ENERGY, 1000000);
							}
							default ->
							{
								log("prep: unknown "+parts[1]);
								return;
							}
						}
						player.setItemInHand(InteractionHand.MAIN_HAND, stack);
						log("prep "+parts[1]+": "+stack);
					});
				}
				case "release" ->
				{
					log("release: using="+mc.player.isUsingItem()+" ticks="+mc.player.getTicksUsingItem());
					// releasing the key makes the client release the item on the next tick
					mc.options.keyUse.setDown(false);
				}
				case "manual" ->
				{
					// manual ENTRY [PAGE]: navigate an open manual
					if(mc.screen instanceof blusunrize.lib.manual.gui.ManualScreen screen)
					{
						var node = screen.getManual().getAllEntriesAndCategories()
								.filter(n -> n.isLeaf()&&n.getLeafData().getLocation().getPath().equals(parts[1]))
								.findFirst();
						if(node.isPresent())
						{
							screen.setCurrentNode(node.get());
							screen.page = parts.length > 2?Integer.parseInt(parts[2]): 0;
							screen.init(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
						}
						else
							log("manual: no entry "+parts[1]);
					}
					else
						log("manual: not open");
				}
				case "holduse" ->
				{
					// press and hold the use key, so that charged items keep being used
					mc.options.keyUse.setDown(true);
					log("holduse: "+mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
				}
				case "held" -> log("held: "+mc.player.getMainHandItem()+" "+mc.player.getMainHandItem().getComponentsPatch()
						+" inventory rods="+mc.player.getInventory().countItem(blusunrize.immersiveengineering.common.register.IEItems.Ingredients.STICK_IRON.asItem()));
				case "attack" ->
				{
					// attack the closest living entity in front of the player
					var target = mc.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, mc.player.getBoundingBox().inflate(4), e -> e!=mc.player)
							.stream().findFirst();
					target.ifPresent(e -> mc.gameMode.attack(mc.player, e));
					log("attack "+target);
				}
				case "mine" ->
				{
					// mine X Y Z TICKS: hold left click on a block
					BlockPos pos = pos(parts, 1);
					int ticks = Integer.parseInt(parts[4]);
					Direction face = parts.length > 5?Direction.byName(parts[5]): Direction.UP;
					mc.gameMode.startDestroyBlock(pos, face);
					MINING = new Object[]{pos, ticks, face};
				}
				case "signal" ->
				{
					BlockPos pos = pos(parts, 1);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> {
						var level = server.overworld();
						StringBuilder out = new StringBuilder("signal "+pos.toShortString()+": best="+level.getBestNeighborSignal(pos)+" has="+level.hasNeighborSignal(pos));
						for(Direction d : Direction.values())
						{
							BlockPos n = pos.relative(d);
							var st = level.getBlockState(n);
							out.append(" ").append(d).append("[src=").append(st.isSignalSource()).append(" weak=").append(st.getSignal(level, n, d)).append(" strong=").append(st.getDirectSignal(level, n, d)).append("]");
						}
						log(out.toString());
					});
				}
				case "state" ->
				{
					BlockPos pos = pos(parts, 1);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> log("state "+pos.toShortString()+": "+server.overworld().getBlockState(pos)));
				}
				case "useitem" -> log("useitem: "+mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)
						+" attackScale="+mc.player.getAttackStrengthScale(1)+" rot="+mc.player.getYRot()+"/"+mc.player.getXRot()+" item="+mc.player.getMainHandItem().getComponentsPatch());
				case "slot" -> mc.player.getInventory().setSelectedSlot(Integer.parseInt(parts[1]));
				case "shot" -> Screenshot.grab(
						mc.gameDirectory, parts[1]+".png", mc.getMainRenderTarget(), 1, c -> {}
				);
				case "close" ->
				{
					if(mc.screen!=null)
						mc.player.closeContainer();
					mc.setScreen(null);
				}
				case "quit" -> mc.stop();
				case "serversave" -> mc.getSingleplayerServer().execute(() -> log("save: "+mc.getSingleplayerServer().saveEverything(false, true, true)));
				default -> log("unknown command "+parts[0]);
			}
		} catch(Exception e)
		{
			IELogger.logger.error("AutoTest: failed to run {}", line, e);
		}
	}

	private static void runCommand(Minecraft mc, String command)
	{
		// run on the integrated server with full permissions, the test world may not allow cheats
		MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
		UUID id = mc.player.getUUID();
		server.execute(() -> {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			server.getCommands().performPrefixedCommand(
					player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.OWNER), command
			);
		});
	}

	private static BlockHitResult hit(BlockPos pos, Direction face)
	{
		Vec3 hit = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(face.getUnitVec3i()).scale(0.5));
		return new BlockHitResult(hit, face, pos, false);
	}

	private static void use(Minecraft mc, BlockPos pos, Direction face)
	{
		mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit(pos, face));
	}

	private static BlockPos pos(String[] parts, int start)
	{
		return new BlockPos(Integer.parseInt(parts[start]), Integer.parseInt(parts[start+1]), Integer.parseInt(parts[start+2]));
	}

	private static void log(String msg)
	{
		IELogger.logger.info("AutoTest: {}", msg);
	}
}
