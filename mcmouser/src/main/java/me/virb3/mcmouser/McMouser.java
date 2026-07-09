package me.virb3.mcmouser;

import net.fabricmc.api.ModInitializer;

/**
 * Common entrypoint. McMouser is a client-only mod, so all of the behaviour
 * lives in {@link me.virb3.mcmouser.client.mixin.MixinMouse}; this initializer
 * exists only to satisfy the "main" entrypoint declared in fabric.mod.json.
 */
public class McMouser implements ModInitializer {
    @Override
    public void onInitialize() {
    }
}
