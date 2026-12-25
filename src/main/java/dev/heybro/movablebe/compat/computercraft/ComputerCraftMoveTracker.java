package dev.heybro.movablebe.compat.computercraft;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import dev.heybro.movablebe.mixin.cc.AbstractComputerBlockEntityAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Holds the original live CC: Tweaked block entity only for the duration of an in-world
 * piston move. The durable copy remains in FrozenLib's serialized piston payload.
 */
public final class ComputerCraftMoveTracker {
    private record PendingKey(Level level, int computerId) {
    }

    private static final Map<PendingKey, AbstractComputerBlockEntity> PENDING = new LinkedHashMap<>();
    private static final Set<AbstractComputerBlockEntity> PENDING_SOURCES =
        Collections.newSetFromMap(new IdentityHashMap<>());

    private ComputerCraftMoveTracker() {
    }

    /**
     * Called by a mixin at the head of FrozenLib's trySaveBlockEntity method. This is
     * the point at which FrozenLib has selected the source entity for piston transit,
     * while the original CC runtime and its block entity are still intact.
     */
    public static synchronized void capture(Level level, BlockEntity blockEntity) {
        if (!(blockEntity instanceof AbstractComputerBlockEntity computer) || level == null) {
            return;
        }

        int computerId = computer.getComputerID();
        if (computerId < 0) {
            return;
        }

        PendingKey key = new PendingKey(level, computerId);
        AbstractComputerBlockEntity replaced = PENDING.put(key, computer);
        if (replaced != null) {
            PENDING_SOURCES.remove(replaced);
        }
        PENDING_SOURCES.add(computer);

        if (computer instanceof TurtleBlockEntity turtle) {
            // Suppress neighbour processing while the block is in the piston transition.
            turtle.notifyMoveStart();
        }
    }

    /**
     * Suppress CC's normal unload for the captured source by object identity. Do not
     * depend on BlockEntity#getLevel(), as Minecraft may be detaching the entity.
     */
    public static synchronized boolean shouldSuppressUnload(AbstractComputerBlockEntity source) {
        return PENDING_SOURCES.contains(source);
    }

    public static void finish(Level level, BlockEntity destinationEntity) {
        if (!(destinationEntity instanceof AbstractComputerBlockEntity destination) || level == null) {
            return;
        }

        int computerId = destination.getComputerID();
        if (computerId < 0) {
            return;
        }

        AbstractComputerBlockEntity source;
        synchronized (ComputerCraftMoveTracker.class) {
            source = PENDING.remove(new PendingKey(level, computerId));
            if (source != null) {
                PENDING_SOURCES.remove(source);
            }
        }

        if (source == null || source == destination) {
            return;
        }

        if (destination instanceof TurtleBlockEntity newTurtle
            && source instanceof TurtleBlockEntity oldTurtle) {
            // This is the same live-state transfer CC calls after its own turtle move:
            // move the running ServerComputer, brain, inventory, upgrades, snapshots,
            // queued commands, and current Lua execution state.
            newTurtle.transferStateFrom(oldTurtle);
            newTurtle.updateRedstone();
            newTurtle.updateInputsImmediately();
        } else {
            // ComputerBlockEntity inherits this protected transfer method. The mixin invoker
            // exposes it without changing CC: Tweaked classes.
            ((AbstractComputerBlockEntityAccessor) destination).movablebe$transferStateFrom(source);
            destination.updateRedstone();
            destination.updateInputsImmediately();
        }
    }

    /**
     * Called at server startup and shutdown. Never retain live block entities across worlds;
     * computer IDs can be reused by a later save opened in the same game process.
     */
    public static synchronized void clear() {
        PENDING.clear();
        PENDING_SOURCES.clear();
    }
}
