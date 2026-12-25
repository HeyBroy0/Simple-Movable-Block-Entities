package dev.heybro.movablebe;

import net.frozenblock.lib.tag.api.ConventionalBlockTags;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.SideChainPart;

import java.util.Set;

public final class MovableBlockRules {
    /*
     * Keep an explicit registry fallback as well as the datapack tag. This makes the
     * allow-list usable by FrozenLib's event even if another datapack accidentally
     * replaces the movablebe tag. FrozenLib's own side-effect tag still includes this
     * same allow-list, and PistonBaseBlockMixin enforces the no-side-effects flag too.
     */
    private static final Set<Identifier> EXPLICIT_MOVABLE_BLOCKS = Set.of(
        id("minecraft", "chest"),
        id("minecraft", "trapped_chest"),
        id("minecraft", "furnace"),
        id("minecraft", "smoker"),
        id("minecraft", "blast_furnace"),
        id("minecraft", "campfire"),
        id("minecraft", "soul_campfire"),
        id("minecraft", "jukebox"),
        id("minecraft", "brewing_stand"),
        id("minecraft", "beehive"),
        id("minecraft", "bee_nest"),
        id("minecraft", "hopper"),
        id("minecraft", "crafter"),
        id("minecraft", "dispenser"),
        id("minecraft", "dropper"),
        id("minecraft", "lectern"),
        id("minecraft", "decorated_pot"),
        id("minecraft", "grindstone"),
        id("minecraft", "anvil"),
        id("minecraft", "chipped_anvil"),
        id("minecraft", "damaged_anvil"),
        id("computercraft", "computer_normal"),
        id("computercraft", "computer_advanced"),
        id("computercraft", "turtle_normal"),
        id("computercraft", "turtle_advanced"),
        id("computercraft", "monitor_normal"),
        id("computercraft", "monitor_advanced"),
        id("computercraft", "disk_drive"),
        id("computercraft", "printer"),
        id("computercraft", "speaker"),
        id("computercraft", "redstone_relay"),
        id("computercraft", "wired_modem"),
        id("computercraft", "wired_modem_full"),
        id("computercraft", "lectern")
    );

    private MovableBlockRules() {
    }

    public static boolean canMove(BlockState state) {
        // Ender chests remain immovable even if an external tag is broadened.
        if (state.is(Blocks.ENDER_CHEST)) {
            return false;
        }

        if (isChest(state) || isShelf(state) || state.is(BlockTags.WALL_SIGNS)) {
            return true;
        }

        Identifier key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return state.is(MovableBlockTags.MOVABLE_BLOCK_ENTITIES)
            || EXPLICIT_MOVABLE_BLOCKS.contains(key);
    }

    /**
     * These vanilla blocks have a hard-coded immovable piston reaction despite
     * being ordinary blocks rather than block entities. The mixin changes only
     * these four registry entries to NORMAL.
     */
    public static boolean overridesPistonPushReaction(BlockState state) {
        return state.is(Blocks.GRINDSTONE)
            || state.is(Blocks.ANVIL)
            || state.is(Blocks.CHIPPED_ANVIL)
            || state.is(Blocks.DAMAGED_ANVIL);
    }

    public static boolean isChest(BlockState state) {
        return !state.is(Blocks.ENDER_CHEST)
            && (state.getBlock() instanceof ChestBlock || state.is(ConventionalBlockTags.CHESTS));
    }

    public static boolean isShelf(BlockState state) {
        return state.is(BlockTags.WOODEN_SHELVES);
    }

    public static boolean isAdhesionBlock(BlockState state) {
        return isChest(state) || isShelf(state);
    }

    /**
     * FrozenLib calls this from its piston adhesion event. Only a valid double-chest
     * pair or an explicitly connected shelf-chain pair is allowed to adhere.
     */
    public static boolean canStickConnectedParts(BlockState first, BlockState second, Direction direction) {
        return canChestsStick(first, second, direction)
            || canShelvesStick(first, second, direction);
    }

    private static boolean canChestsStick(BlockState first, BlockState second, Direction direction) {
        if (!isChest(first) || !isChest(second)) {
            return false;
        }

        ChestType firstType = first.getValueOrElse(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE);
        ChestType secondType = second.getValueOrElse(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE);
        if (firstType == ChestType.SINGLE || secondType == ChestType.SINGLE) {
            return false;
        }

        if (!first.hasProperty(ChestBlock.FACING) || !second.hasProperty(ChestBlock.FACING)) {
            return false;
        }

        Direction firstConnectedDirection = ChestBlock.getConnectedDirection(first);
        if (firstConnectedDirection != direction) {
            return false;
        }

        Direction secondConnectedDirection = ChestBlock.getConnectedDirection(second);
        return firstConnectedDirection == secondConnectedDirection.getOpposite();
    }

    private static boolean canShelvesStick(BlockState first, BlockState second, Direction direction) {
        if (!isShelf(first) || !isShelf(second)) {
            return false;
        }

        SideChainPart firstPart = first.getValueOrElse(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.UNCONNECTED);
        SideChainPart secondPart = second.getValueOrElse(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.UNCONNECTED);
        if (firstPart == SideChainPart.UNCONNECTED || secondPart == SideChainPart.UNCONNECTED) {
            return false;
        }

        if (!first.hasProperty(ShelfBlock.FACING) || !second.hasProperty(ShelfBlock.FACING)) {
            return false;
        }

        Direction facing = first.getValue(ShelfBlock.FACING);
        if (facing != second.getValue(ShelfBlock.FACING)) {
            return false;
        }

        Direction left = facing.getCounterClockWise();
        Direction right = facing.getClockWise();
        Direction oppositeDirection = direction.getOpposite();

        if (firstPart == SideChainPart.CENTER) {
            if (oppositeDirection == left) {
                return secondPart != SideChainPart.RIGHT;
            }
            if (oppositeDirection == right) {
                return secondPart != SideChainPart.LEFT;
            }
            return false;
        }

        if (firstPart == SideChainPart.LEFT) {
            return oppositeDirection == right && secondPart != SideChainPart.LEFT;
        }

        if (firstPart == SideChainPart.RIGHT) {
            return oppositeDirection == left && secondPart != SideChainPart.RIGHT;
        }

        return false;
    }

    private static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
}
