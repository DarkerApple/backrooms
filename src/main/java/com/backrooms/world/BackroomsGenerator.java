package com.backrooms.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Fills each Backrooms chunk with a deterministic maze the first time it loads.
 *
 * <p>The layout is a pure function of (world seed, world x, world z), so adjacent
 * chunks tile together seamlessly and the world is effectively infinite — yet we
 * never subclass the (version-fragile) chunk generator. The dimensions themselves
 * are plain "flat / empty-layers" void worlds; all the geometry comes from here.
 */
public final class BackroomsGenerator {
    private BackroomsGenerator() {}

    /** Must match {@code min_y} in the dimension_type JSONs. */
    public static final int MIN_Y = -16;
    /** Y of the floor slab in every level. */
    public static final int FLOOR_Y = 0;

    /** NOTIFY_LISTENERS only: update clients & lighting, skip costly neighbour updates. */
    private static final int FLAGS = Block.NOTIFY_LISTENERS;

    private static final Block[] FUN_WALLS = {
            Blocks.MAGENTA_WOOL, Blocks.PINK_WOOL, Blocks.LIGHT_BLUE_WOOL,
            Blocks.LIME_WOOL, Blocks.YELLOW_WOOL, Blocks.ORANGE_WOOL
    };

    public static void onChunkLoad(ServerWorld world, WorldChunk chunk) {
        BackroomsLevel level = BackroomsLevel.fromWorld(world);
        if (level == null) {
            return;
        }
        ChunkPos pos = chunk.getPos();
        long key = pos.toLong();
        BuiltChunks built = BuiltChunks.get(world);
        if (built.contains(key)) {
            return;
        }
        generateChunk(world, level, pos);
        built.add(key);
    }

    private static void generateChunk(ServerWorld world, BackroomsLevel level, ChunkPos pos) {
        long seed = world.getSeed();
        BlockPos.Mutable mpos = new BlockPos.Mutable();
        int baseX = pos.getStartX();
        int baseZ = pos.getStartZ();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = baseX + lx;
                int z = baseZ + lz;
                if (level.style() == BackroomsLevel.Style.POOL) {
                    generatePoolColumn(world, level, seed, x, z, mpos);
                } else {
                    generateRoomColumn(world, level, seed, x, z, mpos);
                }
            }
        }
    }

    private static void generateRoomColumn(ServerWorld world, BackroomsLevel level, long seed,
                                           int x, int z, BlockPos.Mutable mpos) {
        int ceilingY = FLOOR_Y + level.roomHeight();

        set(world, mpos.set(x, FLOOR_Y, z), floorStateAt(level, seed, x, z));

        boolean light = isLightPosition(level, x, z);
        set(world, mpos.set(x, ceilingY, z), light ? level.lightState() : level.ceilingState());

        if (isWall(level, seed, x, z)) {
            BlockState wall = wallStateAt(level, seed, x, z);
            for (int y = FLOOR_Y + 1; y < ceilingY; y++) {
                set(world, mpos.set(x, y, z), wall);
            }
        } else if (level.style() == BackroomsLevel.Style.PIPES && isPipe(seed, x, z)) {
            BlockState pipe = Blocks.POLISHED_BASALT.getDefaultState();
            for (int y = FLOOR_Y + 1; y < ceilingY; y++) {
                set(world, mpos.set(x, y, z), pipe);
            }
        }
    }

    private static void generatePoolColumn(ServerWorld world, BackroomsLevel level, long seed,
                                           int x, int z, BlockPos.Mutable mpos) {
        int ceilingY = FLOOR_Y + level.roomHeight();
        int cell = level.cell();
        boolean pillar = Math.floorMod(x, cell) == 0 && Math.floorMod(z, cell) == 0;

        // Tiled basin underneath everything keeps pools shallow and contained.
        set(world, mpos.set(x, FLOOR_Y - 1, z), level.floorState());

        boolean water = !pillar && isPool(seed, x, z);
        set(world, mpos.set(x, FLOOR_Y, z),
                water ? Blocks.WATER.getDefaultState() : level.floorState());

        if (pillar) {
            BlockState post = level.wallState();
            for (int y = FLOOR_Y + 1; y < ceilingY; y++) {
                set(world, mpos.set(x, y, z), post);
            }
        }

        boolean light = isLightPosition(level, x, z);
        set(world, mpos.set(x, ceilingY, z), light ? level.lightState() : level.ceilingState());
    }

    // ------------------------------------------------------------------
    // Layout predicates (pure functions of seed + world coordinates)
    // ------------------------------------------------------------------

    private static boolean isWall(BackroomsLevel level, long seed, int x, int z) {
        int c = level.cell();
        int mx = Math.floorMod(x, c);
        int mz = Math.floorMod(z, c);
        boolean onVx = mx == 0;
        boolean onVz = mz == 0;
        if (!onVx && !onVz) {
            return false; // open room interior
        }
        if (onVx && onVz) {
            return true; // corner post
        }
        int cellX = Math.floorDiv(x, c);
        int cellZ = Math.floorDiv(z, c);
        int doorBound = Math.max(1, c - 3);
        if (onVx) {
            if (rand01(seed, cellX, cellZ, 11) < 0.28) {
                return false; // missing segment -> merged rooms
            }
            int door = 1 + randInt(seed, cellX, cellZ, 12, doorBound);
            return mz != door && mz != door + 1; // punch a 2-wide doorway
        } else {
            if (rand01(seed, cellX, cellZ, 13) < 0.28) {
                return false;
            }
            int door = 1 + randInt(seed, cellX, cellZ, 14, doorBound);
            return mx != door && mx != door + 1;
        }
    }

    private static boolean isLightPosition(BackroomsLevel level, int x, int z) {
        int c = level.cell();
        int half = c / 2;
        return Math.floorMod(x, c) == half && Math.floorMod(z, c) == half;
    }

    private static boolean isPipe(long seed, int x, int z) {
        return rand01(seed, x, z, 21) < 0.045;
    }

    private static boolean isPool(long seed, int x, int z) {
        // Smooth-ish blobs of water using two offset cells.
        return rand01(seed, Math.floorDiv(x, 3), Math.floorDiv(z, 3), 41) < 0.45;
    }

    private static BlockState wallStateAt(BackroomsLevel level, long seed, int x, int z) {
        if (level.colorfulWalls()) {
            int c = level.cell();
            int cellX = Math.floorDiv(x, c);
            int cellZ = Math.floorDiv(z, c);
            return FUN_WALLS[randInt(seed, cellX, cellZ, 31, FUN_WALLS.length)].getDefaultState();
        }
        return level.wallState();
    }

    private static BlockState floorStateAt(BackroomsLevel level, long seed, int x, int z) {
        if (level.colorfulWalls()) {
            boolean even = (Math.floorMod(x, 2) + Math.floorMod(z, 2)) % 2 == 0;
            return (even ? Blocks.WHITE_WOOL : Blocks.LIGHT_BLUE_WOOL).getDefaultState();
        }
        return level.floorState();
    }

    private static void set(ServerWorld world, BlockPos pos, BlockState state) {
        world.setBlockState(pos, state, FLAGS);
    }

    // ------------------------------------------------------------------
    // Deterministic hashing (splitmix64-style)
    // ------------------------------------------------------------------

    private static long hash(long seed, int x, int z, int salt) {
        long h = seed + 0x9E3779B97F4A7C15L;
        h ^= (long) x * 0xC2B2AE3D27D4EB4FL;
        h ^= (long) z * 0x165667B19E3779F9L;
        h ^= (long) salt * 0x27D4EB2F165667C5L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }

    private static double rand01(long seed, int x, int z, int salt) {
        return (hash(seed, x, z, salt) >>> 11) * 0x1.0p-53;
    }

    private static int randInt(long seed, int x, int z, int salt, int bound) {
        return (int) ((hash(seed, x, z, salt) >>> 1) % bound);
    }
}
