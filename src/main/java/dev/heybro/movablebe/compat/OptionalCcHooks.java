package dev.heybro.movablebe.compat;

import dev.heybro.movablebe.MovableBlockEntities;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Keeps CC: Tweaked's classes out of the base mod's verification path.
 * The CC-specific helper is only loaded when that optional mod is installed.
 */
public final class OptionalCcHooks {
    private static final String TRACKER =
        "dev.heybro.movablebe.compat.computercraft.ComputerCraftMoveTracker";

    private OptionalCcHooks() {
    }

    public static void capture(BlockEntity source) {
        invoke("capture", source);
    }

    public static void finish(BlockEntity destination) {
        invoke("finish", destination);
    }

    private static void invoke(String methodName, BlockEntity blockEntity) {
        if (blockEntity == null || !FabricLoader.getInstance().isModLoaded("computercraft")) {
            return;
        }

        try {
            Class<?> tracker = Class.forName(TRACKER, true, OptionalCcHooks.class.getClassLoader());
            Method method = tracker.getMethod(methodName, BlockEntity.class);
            method.invoke(null, blockEntity);
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                 | InvocationTargetException exception) {
            MovableBlockEntities.LOGGER.error(
                "Unable to run optional CC: Tweaked piston hook '{}'.", methodName, exception
            );
        }
    }
}
