package com.backrooms.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles every way of moving between reality and the Backrooms levels:
 * <ul>
 *   <li>Drinking Almond Water (overworld → Level 0, or one level deeper).</li>
 *   <li>The classic "noclip": suffocating in a wall in the dark drops you into Level 0.</li>
 *   <li>Breaking through a level's floor and falling drops you to the next level.</li>
 * </ul>
 */
public final class BackroomsTravel {
    private BackroomsTravel() {}

    private static final Map<UUID, Integer> suffocationTicks = new HashMap<>();
    private static final int SUFFOCATE_TICKS = 30; // ~1.5s of clipping into a wall
    private static final int FALL_DEEPER_Y = BackroomsGenerator.FLOOR_Y - 4;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                tickPlayer(player);
            }
        });
    }

    private static void tickPlayer(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        BackroomsLevel current = BackroomsLevel.fromWorld(world);

        if (current != null) {
            if (player.getY() < FALL_DEEPER_Y) {
                enterLevel(player, current.next());
            }
            return;
        }

        // Outside the Backrooms: noclip into Level 0 if you clip into a wall in the dark.
        if (World.OVERWORLD.equals(world.getRegistryKey())) {
            UUID uuid = player.getUuid();
            boolean dark = world.getLightLevel(player.getBlockPos().up()) < 7;
            if (player.isInsideWall() && dark && !player.isCreative() && !player.isSpectator()) {
                int ticks = suffocationTicks.merge(uuid, 1, Integer::sum);
                if (ticks >= SUFFOCATE_TICKS) {
                    suffocationTicks.remove(uuid);
                    enterLevel(player, BackroomsLevel.LEVEL_0);
                }
            } else {
                suffocationTicks.remove(uuid);
            }
        }
    }

    public static void drinkAlmondWater(ServerPlayerEntity player) {
        BackroomsLevel current = BackroomsLevel.fromWorld(player.getServerWorld());
        enterLevel(player, current == null ? BackroomsLevel.LEVEL_0 : current.next());
    }

    public static void enterLevel(ServerPlayerEntity player, BackroomsLevel level) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerWorld target = server.getWorld(level.worldKey());
        if (target == null) {
            player.sendMessage(Text.literal("§cThat Backrooms level failed to load."), false);
            return;
        }

        int x = (int) Math.floor(player.getX());
        int z = (int) Math.floor(player.getZ());

        // Make sure the arrival chunk has generated, then guarantee a safe pocket.
        target.getChunk(x >> 4, z >> 4);
        carveLanding(target, level, x, z);

        suffocationTicks.remove(player.getUuid());
        player.fallDistance = 0.0f;
        player.teleport(target, x + 0.5, BackroomsGenerator.FLOOR_Y + 1, z + 0.5,
                player.getYaw(), player.getPitch());
        player.fallDistance = 0.0f;
        player.sendMessage(Text.literal("§eYou noclip into " + level.displayName()), true);
    }

    public static void exitToOverworld(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerWorld overworld = server.getWorld(World.OVERWORLD);
        if (overworld == null) {
            return;
        }
        BlockPos spawn = overworld.getSpawnPos();
        player.fallDistance = 0.0f;
        player.teleport(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("§aYou claw your way back to reality."), true);
    }

    /** Carves a guaranteed 3x3 air pocket with a solid floor at the arrival point. */
    private static void carveLanding(ServerWorld world, BackroomsLevel level, int x, int z) {
        int floorY = BackroomsGenerator.FLOOR_Y;
        int top = floorY + level.roomHeight();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.setBlockState(pos.set(x + dx, floorY, z + dz), level.floorState(), Block.NOTIFY_LISTENERS);
                for (int y = floorY + 1; y < top; y++) {
                    world.setBlockState(pos.set(x + dx, y, z + dz), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
        }
    }
}
