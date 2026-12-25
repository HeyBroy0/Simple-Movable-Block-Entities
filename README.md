# Movable Block Entities

A Fabric mod for Minecraft 26.3 that lets pistons move selected block entities without losing their serialized state. FrozenLib provides the piston/block-entity bridge and adhesion events; this mod supplies the allow-list, connected-part rules, and optional CC: Tweaked live-computer handoff.

## Target
- Minecraft 26.3
- Fabric Loader 0.19.5+
- Java 25
- Fabric API 0.166.2+26.3
- Fabric Loom 1.20-SNAPSHOT (non-remapping)
- FrozenLib 3.0.3-mc26.3
- Gradle 9.9.0

Minecraft 26.3 is unobfuscated. The project uses Mojang's class and method names directly and intentionally does not declare a Yarn or official-mappings dependency.

## Build and download
With JDK 25 and Gradle 9.9.0 installed:

```sh
gradle build
```

The built mod is in `build/libs/`. Each successful GitHub Actions build uploads a downloadable artifact named `simple-movable-block-entities` (main JAR and sources JAR); open the successful run under **Actions → Build → Artifacts**.

## Behavior

- All conventional chest blocks (including normal and trapped chests) are pushable; ender chests are explicitly rejected.
- FrozenLib's piston adhesion events are used for chests and wooden shelves. A double chest only adheres to its valid other half; a shelf only adheres to its matching side-chain neighbor. The mod vetoes adhesion between either of those blocks and unrelated blocks, including slime and honey blocks.
- Wall signs are included. Standing signs and both hanging-sign variants are intentionally excluded.
- Vanilla furnace, smoker, blast furnace, campfire, jukebox, brewing stand, beehive, bee nest, hopper, crafter, dispenser, dropper, lectern, and decorated pot are included.
- Grindstones and all three anvil states are ordinary blocks rather than block entities. A piston-reaction mixin explicitly changes only these four vanilla blocks to `PUSH_PULL` (the 26.3 equivalent of normal push/pull behavior), allowing pistons to move them.
- Composter and daylight detector also have no persistent vanilla block entity; their normal block state moves with the block.
- Vanilla and CC: Tweaked lecterns have their powered flag cleared after a piston move. Their saved book data is restored by FrozenLib's block-entity serialization.
- Block-entity NBT travels inside FrozenLib's `PistonMovingBlockEntity` payload. That payload is written and read with the moving piston entity, so a world save/reopen during piston travel does not depend on a static Java-side map.
- Removal side effects are suppressed for allow-listed block entities during piston movement. This prevents inventories from being dropped at the source while the serialized container is also restored at the destination.
- CC: Tweaked runtime capture is attached to FrozenLib's `trySaveBlockEntity` serialization hook, ensuring the original computer block entity is captured before source removal. On arrival, computer/turtle state is transferred using CC: Tweaked's own `transferStateFrom` methods. The pending runtime map is identity-tracked, world-scoped, and cleared on server startup/shutdown; it is not used as durable storage.

## CC: Tweaked

CC: Tweaked is a compile-only compatibility target, not a required runtime dependency. The compatibility target is CC: Tweaked 1.122.0 for Minecraft 26.3 (Modrinth version ID `6Vr5Iwam`). The optional mixins are skipped when CC: Tweaked is absent.

The turtle handoff follows CC: Tweaked's own live-move implementation: the restored turtle adopts the original turtle's brain, inventory, running computer instance and command queue rather than trying to reconstruct them from NBT alone. Normal and advanced computer block entities transfer the existing server-computer identity/runtime instance as well.

## Bedrock parity

This is a Java Edition piston implementation built on FrozenLib. It does not attempt to reproduce Bedrock Edition's distinct piston limits, quasi-connectivity/redstone behavior, or every Bedrock block-movement rule.

## Test checklist

Test in a disposable world before using it on valuable builds:
1. Move a chest with items and a valid double chest using a piston; confirm the inventory only exists at the destination and both halves move together.
2. Push a chest and a shelf chain against slime and honey blocks from both sides; confirm only the connected chest half or shelf-chain members adhere.
3. Move an anvil, chipped anvil, damaged anvil, and grindstone with a piston.
4. Move a chained shelf with the power indicator active; confirm the chain moves together and power is reset.
5. Move each wall-sign wood variant and verify text; verify standing and hanging signs remain immovable.
6. Interrupt and resume smelting, smoking, blasting, brewing and campfire cooking; move a hopper/crafter/dispenser/dropper with contents.
7. Move a vanilla lectern and CC: Tweaked lectern with a book; confirm the book remains and the powered flag resets.
8. With CC: Tweaked installed, run active programs on basic/advanced computers and turtles, push each block, and verify the running program continues without rebooting. Repeat for monitors, disk drive, printer, speaker, relay and wired modem.
9. Save and close the world while a piston is carrying a block entity, then reopen it and verify the piston finishes moving and the block entity's data remains intact.

The repository includes the CC: Tweaked live-instance transfer, but it has not been game-launched in this authoring environment. A successful compile verifies mappings and bytecode linkage, not the full in-game piston lifecycle; the checklist above is still required on an actual 26.3 Fabric instance.
