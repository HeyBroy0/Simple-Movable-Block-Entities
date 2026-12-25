package dev.heybro.movablebe.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.heybro.movablebe.MovableBlockRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Ensure FrozenLib's block-entity removal-side-effect suppression is applied to every
 * block entity in this mod's allow-list. Live CC runtime capture occurs at FrozenLib's
 * own block-entity serialization hook, not at this later source-removal call.
 */
@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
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
