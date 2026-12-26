package dev.heybro.movablebe.mixin;

import dev.heybro.movablebe.MovableBlockRules;
import dev.heybro.movablebe.MovableMovingBlockEntityData;
import dev.heybro.movablebe.compat.OptionalCcHooks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Capture CC's original live block entity exactly when FrozenLib serializes it into
 * a moving piston entity, and persist the original source location for a moved hive.
 */
@Mixin(targets = "net.frozenblock.lib.block.impl.piston.PistonPushUtil")
public abstract class FrozenLibPistonPushUtilMixin {
    @Inject(method = "trySaveBlockEntity", at = @At("HEAD"), require = 1)
    private static void movablebe$captureComputerAndHiveState(
        Level level,
        BlockEntity source,
        BlockEntity pistonMovingEntity,
        CallbackInfoReturnable<Boolean> cir
    ) {
        var sourceState = level.getBlockState(source.getBlockPos());
        if (MovableBlockRules.canMove(sourceState)) {
            OptionalCcHooks.capture(level, source);
        }

        if ((sourceState.is(Blocks.BEEHIVE) || sourceState.is(Blocks.BEE_NEST))
            && pistonMovingEntity instanceof MovableMovingBlockEntityData moveData) {
            moveData.movablebe$setSourceHivePos(source.getBlockPos());
        }
    }
}
