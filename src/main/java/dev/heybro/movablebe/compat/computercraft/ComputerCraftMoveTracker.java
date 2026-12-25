package dev.heybro.movablebe.compat.computercraft;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import dev.heybro.movablebe.mixin.cc.AbstractComputerBlockEntityAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Holds the original live CC: Tweaked block entity while FrozenLib's piston movement
 * serializes and restores the block entity. Computer IDs are unique within a world.
 */
public final class ComputerCraftMoveTracker {
    private static final int MAX_PENDING_MOVES = 256;
    private static final Map<Integer, AbstractComputerBlockEntity> PENDING = new LinkedHashMap<>();

    private ComputerCraftMoveTracker() {
    }

    public static void capture(BlockEntity blockEntity) {
        if (!(blockEntity instanceof AbstractComputerBlockEntity computer)) {
            return;
        }

        int computerId = computer.getComputerID();
        if (computerId < 0) {
            return;
        }

        PENDING.put(computerId, computer);

        if (computer instanceof TurtleBlockEntity turtle) {
            // Suppress neighbour processing while the block is in the piston transition.
            turtle.notifyMoveStart();
        }

        while (PENDING.size() > MAX_PENDING_MOVES) {
            Integer eldest = PENDING.keySet().iterator().next();
            PENDING.remove(eldest);
        }
    }

    /**
     * Called from optional CC unload mixins. A source captured for piston transit must
     * retain its live ServerComputer until the destination block entity claims it.
     */
    public static boolean shouldSuppressUnload(AbstractComputerBlockEntity source) {
        return PENDING.containsValue(source);
    }

    public static void finish(BlockEntity destinationEntity) {
        if (!(destinationEntity instanceof AbstractComputerBlockEntity destination)) {
            return;
        }

        int computerId = destination.getComputerID();
        if (computerId < 0) {
            return;
        }

        AbstractComputerBlockEntity source = PENDING.remove(computerId);
        if (source == null || source == destination) {
            return;
        }

        if (destination instanceof TurtleBlockEntity newTurtle
            && source instanceof TurtleBlockEntity oldTurtle) {
            // CC: Tweaked's own turtle movement uses this method to transfer the running
            // computer, brain, queued commands, inventory, upgrades and snapshots.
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
}
