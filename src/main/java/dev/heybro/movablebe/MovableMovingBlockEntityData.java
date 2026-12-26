package dev.heybro.movablebe;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * Additional source metadata persisted with a moving piston entity.
 * Used to retarget free bees that remember a moved hive's old position.
 */
public interface MovableMovingBlockEntityData {
    void movablebe$setSourceHivePos(@Nullable BlockPos pos);

    @Nullable
    BlockPos movablebe$getSourceHivePos();
}
