package dev.heybro.movablebe.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Empty wall signs are no-ops when moved, so leave them in place.
 * Text or click-command signs remain piston movable.
 */
@Mixin(PistonBaseBlock.class)
public abstract class EmptyWallSignPistonMixin {
    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true, require = 1)
    private static void movablebe$rejectEmptyWallSigns(
        BlockState state,
        Level level,
        BlockPos pos,
        Direction direction,
        boolean allowDestroyable,
        Direction connectionDirection,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!state.is(BlockTags.WALL_SIGNS)
            || !(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) {
            return;
        }

        boolean hasFrontContent = sign.getText(SignTextSlot.FRONT).hasMessage(false)
            || sign.getText(SignTextSlot.FRONT).hasAnyClickCommands(false);
        boolean hasBackContent = sign.getText(SignTextSlot.BACK).hasMessage(false)
            || sign.getText(SignTextSlot.BACK).hasAnyClickCommands(false);

        if (!hasFrontContent && !hasBackContent) {
            cir.setReturnValue(false);
        }
    }
}
