package com.backrooms.world;

import com.backrooms.Backrooms;
import com.backrooms.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.function.Supplier;

/**
 * Every Backrooms "level" is its own dimension. A single data-driven palette +
 * {@link Style} drives the generator, so adding another level later is just a new
 * enum constant plus three small JSON files (dimension, dimension_type, biome).
 */
public enum BackroomsLevel {
    LEVEL_0("level_0", "Level 0 — The Lobby", Style.ROOMS,
            () -> ModBlocks.DAMP_CARPET, () -> ModBlocks.YELLOW_WALLPAPER,
            () -> ModBlocks.CEILING_TILE, () -> ModBlocks.FLUORESCENT_LIGHT,
            5, 9, false),

    LEVEL_1("level_1", "Level 1 — Habitable Zone", Style.ROOMS,
            () -> Blocks.SMOOTH_STONE, () -> Blocks.GRAY_CONCRETE,
            () -> Blocks.POLISHED_ANDESITE, () -> ModBlocks.FLUORESCENT_LIGHT,
            7, 13, false),

    LEVEL_2("level_2", "Level 2 — Pipe Dreams", Style.PIPES,
            () -> Blocks.DEEPSLATE_TILES, () -> Blocks.DEEPSLATE_BRICKS,
            () -> Blocks.DEEPSLATE_TILES, () -> ModBlocks.FLUORESCENT_LIGHT,
            4, 5, false),

    LEVEL_37("level_37", "Level 37 — The Poolrooms", Style.POOL,
            () -> ModBlocks.POOL_TILE, () -> Blocks.QUARTZ_PILLAR,
            () -> ModBlocks.POOL_TILE, () -> Blocks.SEA_LANTERN,
            7, 7, false),

    LEVEL_FUN("level_fun", "Level Fun =)", Style.ROOMS,
            () -> Blocks.PINK_WOOL, () -> Blocks.MAGENTA_WOOL,
            () -> Blocks.WHITE_WOOL, () -> Blocks.SEA_LANTERN,
            6, 9, true),

    LEVEL_RUN("level_run", "Level ! — Run For Your Life", Style.ROOMS,
            () -> Blocks.POLISHED_BLACKSTONE, () -> Blocks.BLACK_CONCRETE,
            () -> Blocks.POLISHED_BLACKSTONE, () -> Blocks.SHROOMLIGHT,
            4, 17, false);

    public enum Style { ROOMS, POOL, PIPES }

    /** Travel order used by Almond Water and by "falling deeper" between levels. */
    private static final BackroomsLevel[] ORDER = {
            LEVEL_0, LEVEL_1, LEVEL_2, LEVEL_37, LEVEL_FUN, LEVEL_RUN
    };

    private final String path;
    private final String displayName;
    private final Style style;
    private final Supplier<Block> floor;
    private final Supplier<Block> wall;
    private final Supplier<Block> ceiling;
    private final Supplier<Block> light;
    private final int roomHeight;
    private final int cell;
    private final boolean colorfulWalls;

    BackroomsLevel(String path, String displayName, Style style,
                   Supplier<Block> floor, Supplier<Block> wall, Supplier<Block> ceiling,
                   Supplier<Block> light, int roomHeight, int cell, boolean colorfulWalls) {
        this.path = path;
        this.displayName = displayName;
        this.style = style;
        this.floor = floor;
        this.wall = wall;
        this.ceiling = ceiling;
        this.light = light;
        this.roomHeight = roomHeight;
        this.cell = cell;
        this.colorfulWalls = colorfulWalls;
    }

    public String path() { return path; }
    public String displayName() { return displayName; }
    public Style style() { return style; }
    public int roomHeight() { return roomHeight; }
    public int cell() { return cell; }
    public boolean colorfulWalls() { return colorfulWalls; }

    public BlockState floorState() { return floor.get().getDefaultState(); }
    public BlockState wallState() { return wall.get().getDefaultState(); }
    public BlockState ceilingState() { return ceiling.get().getDefaultState(); }
    public BlockState lightState() { return light.get().getDefaultState(); }

    public RegistryKey<World> worldKey() {
        return RegistryKey.of(RegistryKeys.WORLD, Backrooms.id(path));
    }

    public BackroomsLevel next() {
        for (int i = 0; i < ORDER.length; i++) {
            if (ORDER[i] == this) {
                return ORDER[(i + 1) % ORDER.length];
            }
        }
        return LEVEL_0;
    }

    public static BackroomsLevel fromWorld(World world) {
        RegistryKey<World> key = world.getRegistryKey();
        for (BackroomsLevel level : values()) {
            if (level.worldKey().equals(key)) {
                return level;
            }
        }
        return null;
    }

    public static BackroomsLevel fromServerWorld(ServerWorld world) {
        return fromWorld(world);
    }

    public static BackroomsLevel byPath(String path) {
        for (BackroomsLevel level : values()) {
            if (level.path.equals(path)) {
                return level;
            }
        }
        return null;
    }
}
