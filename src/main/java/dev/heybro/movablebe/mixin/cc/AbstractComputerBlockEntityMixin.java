package dev.heybro.movablebe.mixin.cc;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import dev.heybro.movablebe.compat.computercraft.ComputerCraftMoveTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CC: Tweaked normally closes the ServerComputer when its block entity is removed.
 * During a piston transit that would kill the running Lua environment before the
 * restored block entity has a chance to adopt it.
 */
@Mixin(AbstractComputerBlockEntity.class)
public abstract class AbstractComputerBlockEntityMixin {
    @Inject(method = "unload", at = @At("HEAD"), cancellable = true)
    private void movablebe$keepComputerAliveDuringPistonMove(CallbackInfo info) {
        if (ComputerCraftMoveTracker.shouldSuppressUnload((AbstractComputerBlockEntity) (Object) this)) {
            info.cancel();
        }
    }
}
