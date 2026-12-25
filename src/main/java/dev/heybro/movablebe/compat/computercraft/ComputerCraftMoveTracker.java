package dev.heybro.movablebe.compat.computercraft;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import dev.heybro.movablebe.mixin.cc.AbstractComputerBlockEntityAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Holds the original live CC: Tweaked block entity only for the duration of an in-world
 * piston move. The durable copy remains in FrozenLib's serialized piston payload.
 */
public final class ComputerCraftMoveTracker {
    private record PendingKey(Level level, int computerId) {
    }

    private static final Map<PendingKey, AbstractComputerBlockEntity> PENDING = new LinkedHashMap<>();

    private ComputerCraftMoveTracker() {
    }

    public static synchronized void capture(BlockEntity blockEntity) {
        if (!(blockEntity instanceof AbstractComputerBlockEntity computer)) {
            return;
        }

        int computerId = computer.getComputerID();
        Level level = computer.getLevel();
        if (computerId < 0 || level == null) {
            return;
        }

        PENDING.put(new PendingKey(level, computerId), computer);

        if (computer instanceof TurtleBlockEntity turtle) {
            // Suppress neighbour processing while the block is in the piston transition.
            turtle.notifyMoveStart();
        }
    }

    /**
     * Suppress CC's normal unload only for the exact source entity captured in this world.
     */
    public static synchronized boolean shouldSuppressUnload(AbstractComputerBlockEntity source) {
        int computerId = source.getComputerID();
        Level level = source.getLevel();
        return computerId >= 0 && level != null
            && PENDING.get(new PendingKey(level, computerId)) == source;
    }

    public static void finish(BlockEntity destinationEntity) {
        if (!(destinationEntity instanceof AbstractComputerBlockEntity destination)) {
            return;
        }

        int computerId = destination.getComputerID();
        Level level = destination.getLevel();
        if (computerId < 0 || level == null) {
            return;
        }

        AbstractComputerBlockEntity source;
        synchronized (ComputerCraftMoveTracker.class) {
            source = PENDING.remove(new PendingKey(level, computerId));
        }
        if (source == null || source == destination) {
            return;
        }

        if (destination instanceof TurtleBlockEntity newTurtle
            && source instanceof TurtleBlockEntity oldTurtle) {
            // Follow CC: Tweaked's own turtle movement: transfer the original runtime,
            // brain, inventory, upgrades, snapshots and queued commands.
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
    }
}
