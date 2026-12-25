package dev.heybro.movablebe.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.heybro.movablebe.compat.OptionalCcHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Capture an optional CC: Tweaked live computer before the source block entity is detached.
 *
 * The injection point intentionally matches FrozenLib's source-removal operation in
 * PistonBaseBlock.moveBlocks, so this hook runs while the original block entity is available.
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
    private boolean movablebe$captureLiveComputer(
        Level level,
        BlockPos pos,
        BlockState replacement,
        int flags,
        Operation<Boolean> original
    ) {
        OptionalCcHooks.capture(level.getBlockEntity(pos));
        return original.call(level, pos, replacement, flags);
    }
}
