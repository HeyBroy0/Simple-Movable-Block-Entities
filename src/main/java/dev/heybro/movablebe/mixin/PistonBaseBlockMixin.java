package dev.heybro.movablebe.mixin;

import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.heybro.movablebe.MovableBlockEntityMoveHooks;
import dev.heybro.movablebe.MovableBlockRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Normalize lecterns before they enter a moving-piston entity, and suppress block-entity
 * removal side effects for movable containers while FrozenLib serializes their NBT.
 */
@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
    @ModifyArg(
        method = "moveBlocks",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/piston/MovingPistonBlock;newMovingBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;ZZ)Lnet/minecraft/world/level/block/entity/BlockEntity;",
            ordinal = 0
        ),
        index = 2,
        require = 1
    )
    private BlockState movablebe$depowerLecternBeforePistonTransit(BlockState movedState) {
        return MovableBlockEntityMoveHooks.prepareMovedState(movedState);
    }

    @WrapOperation(
        method = "moveBlocks",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Ljava/util/Map;keySet()Ljava/util/Set;"
            )
        )
    )
    private boolean movablebe$preserveBlockEntityOnRemoval(
        Level level,
        BlockPos pos,
        BlockState replacement,
        int flags,
        Operation<Boolean> original
    ) {
        BlockState sourceState = level.getBlockState(pos);
        if (sourceState.hasBlockEntity() && MovableBlockRules.canMove(sourceState)) {
            // Skip block-entity pre-removal side effects so containers do not spill
            // their contents at the source while FrozenLib carries their saved NBT.
            flags |= PistonBaseBlock.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;
        }

        return original.call(level, pos, replacement, flags);
    }
}
