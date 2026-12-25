package dev.heybro.movablebe.mixin;

import dev.heybro.movablebe.MovableBlockRules;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Grindstones and anvils are ordinary blocks, not block entities. Their vanilla
 * piston reaction is BLOCK, so FrozenLib's movable-block-entity tag cannot enable
 * them. Override only these explicit block states.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class PistonReactionMixin {
    @Inject(method = "getPistonPushReaction", at = @At("HEAD"), cancellable = true, require = 1)
    private void movablebe$allowAnvilsAndGrindstones(CallbackInfoReturnable<PushReaction> cir) {
        BlockState state = (BlockState) (Object) this;
        if (MovableBlockRules.overridesPistonPushReaction(state)) {
            cir.setReturnValue(PushReaction.PUSH_PULL);
        }
    }
}
