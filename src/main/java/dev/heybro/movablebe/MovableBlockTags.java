package dev.heybro.movablebe;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class MovableBlockTags {
    public static final TagKey<Block> MOVABLE_BLOCK_ENTITIES = TagKey.create(
        Registries.BLOCK,
        Identifier.fromNamespaceAndPath(MovableBlockEntities.MOD_ID, "movable_block_entities")
    );

    private MovableBlockTags() {
    }
}
