package dev.heybro.movablebe;

import dev.heybro.movablebe.compat.OptionalCcHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

public final class MovableBlockEntityMoveHooks {
    private static final Identifier CC_LECTERN_ID =
        Identifier.fromNamespaceAndPath("computercraft", "lectern");

    private MovableBlockEntityMoveHooks() {
    }

    /**
     * Normalize the moved state before it is stored inside the moving-piston entity.
     * This prevents a powered lectern from existing at the destination even briefly.
     */
    public static BlockState prepareMovedState(BlockState movedState) {
        if (isLectern(movedState)
            && movedState.hasProperty(BlockStateProperties.POWERED)
            && movedState.getValue(BlockStateProperties.POWERED)) {
            return movedState.setValue(BlockStateProperties.POWERED, false);
        }

        return movedState;
    }

    public static void afterMove(Level level, BlockPos pos, BlockState movedState, BlockEntity movingBlockEntity) {
        BlockEntity movedEntity = level.getBlockEntity(pos);
        OptionalCcHooks.finish(level, movedEntity);

        // The hive BE's saved occupants are recreated relative to its new position by vanilla.
        // Bees that are already outside the hive still remember its former coordinates, so
        // retarget nearby bees whose hive memory points to the source location.
        if (isBeehive(movedState)
            && movingBlockEntity instanceof MovableMovingBlockEntityData moveData) {
            BlockPos sourceHivePos = moveData.movablebe$getSourceHivePos();
            if (sourceHivePos != null && !sourceHivePos.equals(pos)) {
                relocateBeesRememberingHive(level, sourceHivePos, pos);
            }
        }

        // Restored jukebox NBT retains the server-side elapsed tick count. Re-emit the
        // ordinary start event at the destination so nearby clients begin hearing it again.
        // The vanilla event does not carry a seek offset, so client audio restarts at the
        // beginning even though the server's playback timer continues from its saved offset.
        if (movedEntity instanceof JukeboxBlockEntity jukebox) {
            replayJukeboxAtDestination(level, pos, jukebox);
        }
    }

    private static void relocateBeesRememberingHive(Level level, BlockPos oldHivePos, BlockPos newHivePos) {
        AABB searchArea = new AABB(oldHivePos).inflate(64.0);
        for (Bee bee : level.getEntitiesOfClass(
            Bee.class,
            searchArea,
            candidate -> oldHivePos.equals(candidate.getHivePos())
        )) {
            bee.setHivePos(newHivePos);
            bee.getNavigation().stop();
        }
    }

    private static void replayJukeboxAtDestination(Level level, BlockPos pos, JukeboxBlockEntity jukebox) {
        var songPlayer = jukebox.getSongPlayer();
        if (!songPlayer.isPlaying()) {
            return;
        }

        JukeboxSong song = songPlayer.getSong();
        if (song == null) {
            return;
        }

        int songId = level.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG).getId(song);
        if (songId >= 0) {
            level.levelEvent(null, 1010, pos, songId);
        }
    }

    private static boolean isBeehive(BlockState state) {
        return state.is(Blocks.BEEHIVE) || state.is(Blocks.BEE_NEST);
    }

    private static boolean isLectern(BlockState state) {
        if (state.is(Blocks.LECTERN)) {
            return true;
        }
        return CC_LECTERN_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}
