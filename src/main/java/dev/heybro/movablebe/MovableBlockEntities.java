package dev.heybro.movablebe;

import dev.heybro.movablebe.compat.OptionalCcHooks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MovableBlockEntities implements ModInitializer {
    public static final String MOD_ID = "movablebe";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // Runtime computer instances are only an in-memory optimization for a single
        // running server. FrozenLib persists the carried BlockEntity NBT in the moving
        // piston entity, so never allow references from a previous world to survive.
        ServerLifecycleEvents.SERVER_STARTING.register(server -> OptionalCcHooks.clear());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> OptionalCcHooks.clear());

        LOGGER.info("Simple Movable Block Entities initialized.");
    }
}
