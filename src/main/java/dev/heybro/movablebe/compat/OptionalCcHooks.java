package dev.heybro.movablebe.compat;

import dev.heybro.movablebe.MovableBlockEntities;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.Level;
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

    public static void capture(Level level, BlockEntity source) {
        invoke(
            "capture",
            new Class<?>[]{Level.class, BlockEntity.class},
            level,
            source
        );
    }

    public static void finish(Level level, BlockEntity destination) {
        invoke(
            "finish",
            new Class<?>[]{Level.class, BlockEntity.class},
            level,
            destination
        );
    }

    /**
     * Drop live references from a closed server before another world can reuse computer IDs.
     * The in-flight block state itself is persisted by FrozenLib in the moving piston entity.
     */
    public static void clear() {
        if (!FabricLoader.getInstance().isModLoaded("computercraft")) {
            return;
        }

        try {
            Class<?> tracker = Class.forName(TRACKER, true, OptionalCcHooks.class.getClassLoader());
            Method method = tracker.getMethod("clear");
            method.invoke(null);
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                 | InvocationTargetException exception) {
            MovableBlockEntities.LOGGER.error("Unable to clear optional CC: Tweaked piston state.", exception);
        }
    }

    private static void invoke(String methodName, Class<?>[] parameterTypes, Object... arguments) {
        if (!FabricLoader.getInstance().isModLoaded("computercraft")) {
            return;
        }

        try {
            Class<?> tracker = Class.forName(TRACKER, true, OptionalCcHooks.class.getClassLoader());
            Method method = tracker.getMethod(methodName, parameterTypes);
            method.invoke(null, arguments);
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                 | InvocationTargetException exception) {
            MovableBlockEntities.LOGGER.error(
                "Unable to run optional CC: Tweaked piston hook '{}'.", methodName, exception
            );
        }
    }
}
