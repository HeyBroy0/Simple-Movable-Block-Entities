package dev.heybro.movablebe.mixin.cc;

import dan200.computercraft.shared.turtle.blocks.TurtleBlockEntity;
import dev.heybro.movablebe.compat.computercraft.ComputerCraftMoveTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TurtleBlockEntity overrides unload(), so its override must also be guarded.
 */
@Mixin(TurtleBlockEntity.class)
public abstract class TurtleBlockEntityMixin {
    @Inject(method = "unload", at = @At("HEAD"), cancellable = true)
    private void movablebe$keepTurtleAliveDuringPistonMove(CallbackInfo info) {
        if (ComputerCraftMoveTracker.shouldSuppressUnload((TurtleBlockEntity) (Object) this)) {
            info.cancel();
        }
    }
}
