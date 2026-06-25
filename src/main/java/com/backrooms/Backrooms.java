package com.backrooms;

import com.backrooms.command.BackroomsCommand;
import com.backrooms.world.BackroomsGenerator;
import com.backrooms.world.BackroomsTravel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for The Backrooms mod.
 *
 * <p>The mod adds several infinite "liminal space" dimensions. Their signature
 * evenly-lit, unsettling look is produced purely by custom dimension types
 * ({@code ambient_light = 1.0}, no skylight) and per-level fog biomes — there is
 * deliberately <b>no shader dependency</b>, so it works on macOS out of the box.
 */
public class Backrooms implements ModInitializer {
    public static final String MOD_ID = "backrooms";
    public static final Logger LOGGER = LoggerFactory.getLogger("The Backrooms");

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Force registration of blocks and items.
        ModBlocks.init();
        ModItems.init();

        // Build the maze for each Backrooms chunk the first time it loads. We use a
        // void (flat, empty-layers) dimension and fill it deterministically here, so
        // we never have to touch the version-fragile chunk-generator internals.
        ServerChunkEvents.CHUNK_LOAD.register(BackroomsGenerator::onChunkLoad);

        // Travel between levels (Almond Water, noclip-on-suffocation, falling deeper).
        BackroomsTravel.register();

        // /backrooms tp|exit|list helper command.
        BackroomsCommand.register();

        LOGGER.info("The Backrooms have opened. Watch your step.");
    }
}
