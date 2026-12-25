package dev.heybro.movablebe;

import dev.heybro.movablebe.compat.OptionalCcHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class MovableBlockEntityMoveHooks {
    private static final Identifier CC_LECTERN_ID =
        Identifier.fromNamespaceAndPath("computercraft", "lectern");

    private MovableBlockEntityMoveHooks() {
    }

    public static void afterMove(Level level, BlockPos pos, BlockState movedState) {
        BlockEntity movedEntity = level.getBlockEntity(pos);
        if (movedEntity != null) {
            OptionalCcHooks.finish(movedEntity);
        }

        // Keep the book, but do not leave a lectern in its powered state after piston travel.
        if (isLectern(movedState) && movedState.hasProperty(BlockStateProperties.POWERED)
            && movedState.getValue(BlockStateProperties.POWERED)) {
            BlockState unpowered = movedState.setValue(BlockStateProperties.POWERED, false);
            level.setBlock(pos, unpowered, Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isLectern(BlockState state) {
        if (state.is(Blocks.LECTERN)) {
            return true;
        }
        return CC_LECTERN_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}
