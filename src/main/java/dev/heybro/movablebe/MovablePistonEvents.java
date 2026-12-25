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
    PistonEvents.OnMovingBlockSet,
    CommonEventEntrypoint {

    @Override
    public PistonEvents.PushResult determineBlockEntityPushResult(BlockState state, @Nullable Direction direction) {
        // FAIL is deliberate: PASS would fall through to FrozenLib's broad conventional chest tag
        // and could accidentally make an Ender Chest movable.
        if (state.is(Blocks.ENDER_CHEST)) {
            return PistonEvents.PushResult.FAIL;
        }

        return MovableBlockRules.canMove(state)
            ? PistonEvents.PushResult.SUCCESS
            : PistonEvents.PushResult.PASS;
    }

    @Override
    public void onMovingBlockSet(
        Level level,
        BlockPos pos,
        BlockState movedState,
        PistonMovingBlockEntity movingBlockEntity
    ) {
        MovableBlockEntityMoveHooks.afterMove(level, pos, movedState);
    }
}
