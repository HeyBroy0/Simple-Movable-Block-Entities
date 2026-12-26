package dev.heybro.movablebe.mixin;

import dev.heybro.movablebe.MovableMovingBlockEntityData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Persists the original hive position alongside FrozenLib's payload, so external bees
 * can be retargeted correctly even if the world is saved while the piston is moving.
 */
@Mixin(PistonMovingBlockEntity.class)
public abstract class MovableMovingBlockEntityMixin implements MovableMovingBlockEntityData {
    @Unique
    @Nullable
    private BlockPos movablebe$sourceHivePos;

    @Override
    public void movablebe$setSourceHivePos(@Nullable BlockPos pos) {
        this.movablebe$sourceHivePos = pos;
    }

    @Override
    @Nullable
    public BlockPos movablebe$getSourceHivePos() {
        return this.movablebe$sourceHivePos;
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void movablebe$loadSourceHivePos(ValueInput input, CallbackInfo ci) {
        this.movablebe$sourceHivePos = input
            .read("movablebe_SourceHivePos", BlockPos.CODEC)
            .orElse(null);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void movablebe$saveSourceHivePos(ValueOutput output, CallbackInfo ci) {
        output.storeNullable("movablebe_SourceHivePos", BlockPos.CODEC, this.movablebe$sourceHivePos);
    }
}
