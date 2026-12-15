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
		if(hammerQueue!=null)
		{
			boolean formed = hammerBox.stream().anyMatch(
					p -> BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(p).getBlock()).getPath().equals(hammerTarget)
			);
			if(formed||hammerQueue.isEmpty())
			{
				log("hammer "+hammerTarget+": "+(formed?"formed": "NOT formed"));
				hammerQueue = null;
				waitTicks = 20;
			}
			else
			{
				BlockHitResult hit = hammerQueue.poll();
				mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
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
				case "cmd" ->
				{
					// run on the integrated server with full permissions, the test world may not allow cheats
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					UUID id = mc.player.getUUID();
					String command = line.substring(4);
					server.execute(() -> {
						ServerPlayer player = server.getPlayerList().getPlayer(id);
						server.getCommands().performPrefixedCommand(
								player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.OWNER), command
						);
					});
				}
				case "use" -> use(mc, pos(parts, 1), parts.length > 4?Direction.byName(parts[4]): Direction.UP);
				case "hammer" ->
				{
					hammerTarget = parts[1];
					BlockPos a = pos(parts, 2), b = pos(parts, 5);
					hammerQueue = new ArrayDeque<>();
					List<BlockPos> box = new java.util.ArrayList<>();
					for(BlockPos p : BlockPos.betweenClosed(a, b))
						if(!mc.level.getBlockState(p).isAir())
						{
							box.add(p.immutable());
							for(Direction d : Direction.Plane.HORIZONTAL)
								hammerQueue.add(hit(p.immutable(), d));
						}
					hammerBox = box;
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
						log(out+(be==null?"no block entity": ""));
					});
				}
				case "entities" ->
				{
					BlockPos a = pos(parts, 1), b = pos(parts, 4);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> log("entities: "+server.overworld().getEntities(
							(net.minecraft.world.entity.Entity)null, new net.minecraft.world.phys.AABB(Vec3.atLowerCornerOf(a), Vec3.atLowerCornerOf(b)), e -> true
					)));
				}
				case "state" ->
				{
					BlockPos pos = pos(parts, 1);
					MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
					server.execute(() -> log("state "+pos.toShortString()+": "+server.overworld().getBlockState(pos)));
				}
				case "useitem" -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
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
				default -> log("unknown command "+parts[0]);
			}
		} catch(Exception e)
		{
			IELogger.logger.error("AutoTest: failed to run {}", line, e);
		}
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
