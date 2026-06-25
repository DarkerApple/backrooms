package com.backrooms;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

/**
 * Custom blocks that make up the iconic Level 0 palette (and the Poolrooms).
 * Everything else re-uses vanilla blocks to keep the texture set small.
 */
public final class ModBlocks {
    private ModBlocks() {}

    public static final Block YELLOW_WALLPAPER = register("yellow_wallpaper",
            new Block(AbstractBlock.Settings.create()
                    .strength(0.8f)
                    .sounds(BlockSoundGroup.WOOD)));

    public static final Block DAMP_CARPET = register("damp_carpet",
            new Block(AbstractBlock.Settings.create()
                    .strength(0.6f)
                    .sounds(BlockSoundGroup.WOOL)));

    public static final Block CEILING_TILE = register("ceiling_tile",
            new Block(AbstractBlock.Settings.create()
                    .strength(0.6f)
                    .sounds(BlockSoundGroup.STONE)));

    public static final Block FLUORESCENT_LIGHT = register("fluorescent_light",
            new Block(AbstractBlock.Settings.create()
                    .strength(0.4f)
                    .luminance(state -> 15)
                    .sounds(BlockSoundGroup.GLASS)));

    public static final Block POOL_TILE = register("pool_tile",
            new Block(AbstractBlock.Settings.create()
                    .strength(1.2f)
                    .sounds(BlockSoundGroup.STONE)));

    private static Block register(String name, Block block) {
        Registry.register(Registries.ITEM, Backrooms.id(name), new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, Backrooms.id(name), block);
    }

    /** Referencing this method forces the class (and its static registrations) to load. */
    public static void init() {}
}
