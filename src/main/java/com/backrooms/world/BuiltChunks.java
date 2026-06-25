package com.backrooms.world;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

/**
 * Remembers which chunks of a Backrooms dimension have already had their maze
 * carved, so a chunk is generated exactly once and player modifications are never
 * overwritten when the chunk reloads.
 */
public class BuiltChunks extends PersistentState {
    private static final String ID = "backrooms_built_chunks";
    private final LongOpenHashSet built = new LongOpenHashSet();

    public boolean contains(long chunkPos) {
        return built.contains(chunkPos);
    }

    public void add(long chunkPos) {
        if (built.add(chunkPos)) {
            markDirty();
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putLongArray("built", built.toLongArray());
        return nbt;
    }

    public static BuiltChunks fromNbt(NbtCompound nbt) {
        BuiltChunks state = new BuiltChunks();
        for (long value : nbt.getLongArray("built")) {
            state.built.add(value);
        }
        return state;
    }

    public static BuiltChunks get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(BuiltChunks::fromNbt, BuiltChunks::new, ID);
    }
}
