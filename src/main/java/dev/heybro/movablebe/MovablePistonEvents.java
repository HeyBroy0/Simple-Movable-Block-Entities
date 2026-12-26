package dev.heybro.movablebe;

import net.frozenblock.lib.block.api.piston.PistonEvents;
import net.frozenblock.lib.entrypoint.api.CommonEventEntrypoint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * FrozenLib discovers this instance through the "frozenlib:events" Fabric entrypoint.
 */
public final class MovablePistonEvents implements
    PistonEvents.DetermineBlockEntityPushResult,
    PistonEvents.DetermineBlockStickiness,
    PistonEvents.TryStickBlocksTogether,
    PistonEvents.OnMovingBlockSet,
    CommonEventEntrypoint {

    @Override
    public PistonEvents.PushResult determineBlockEntityPushResult(BlockState state, @Nullable Direction direction) {
        if (state.is(Blocks.ENDER_CHEST)) {
            return PistonEvents.PushResult.FAIL;
        }

        return MovableBlockRules.canMove(state)
            ? PistonEvents.PushResult.SUCCESS
            : PistonEvents.PushResult.PASS;
    }

    @Override
    public PistonEvents.StickyResult determineBlockStickiness(BlockState state, Direction direction) {
        if (!MovableBlockRules.isAdhesionBlock(state)) {
            return PistonEvents.StickyResult.PASS;
        }

        return MovableBlockRules.canMove(state)
            ? PistonEvents.StickyResult.SUCCESS
            : PistonEvents.StickyResult.FAIL;
    }

    @Override
    public PistonEvents.StickTogetherResult tryStickBlocksTogether(
        BlockState previousState,
        BlockState nextState,
        Direction direction
    ) {
        // Leave vanilla slime/honey behavior untouched unless a chest or shelf is
        // involved. Such blocks may only adhere to their own connected counterpart.
        if (!MovableBlockRules.isAdhesionBlock(previousState)
            && !MovableBlockRules.isAdhesionBlock(nextState)) {
            return PistonEvents.StickTogetherResult.PASS;
        }

        return MovableBlockRules.canStickConnectedParts(previousState, nextState, direction)
            ? PistonEvents.StickTogetherResult.SUCCESS
            : PistonEvents.StickTogetherResult.FAIL;
    }

    @Override
    public void onMovingBlockSet(
        Level level,
        BlockPos pos,
        BlockState movedState,
        PistonMovingBlockEntity movingBlockEntity
    ) {
        MovableBlockEntityMoveHooks.afterMove(level, pos, movedState, movingBlockEntity);
    }
}
