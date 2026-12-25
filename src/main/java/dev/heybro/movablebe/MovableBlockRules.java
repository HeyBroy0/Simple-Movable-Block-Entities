package dev.heybro.movablebe;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class MovableBlockRules {
    private MovableBlockRules() {
    }

    public static boolean canMove(BlockState state) {
        // Ender chests are intentionally immovable, including if another tag is added later.
        if (state.is(Blocks.ENDER_CHEST)) {
            return false;
        }

        // This also catches modded ChestBlock subclasses. The conventional chest tag below
        // keeps FrozenLib's "skip removal side-effects" path active for convention-compliant chests.
        if (state.getBlock() instanceof ChestBlock) {
            return true;
        }

        // FrozenLib has native stick-together handling for the vanilla shelf chain properties.
        if (state.is(BlockTags.WOODEN_SHELVES)) {
            return true;
        }

        return state.is(MovableBlockTags.MOVABLE_BLOCK_ENTITIES);
    }
}
