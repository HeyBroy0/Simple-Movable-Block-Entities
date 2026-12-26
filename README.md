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
- Non-empty wall signs are pushable. Empty wall signs (no text and no click commands on either side), standing signs, and hanging signs are not.
- Floor and wall banners are movable. Daylight sensors, grindstones and all three anvil states use a narrowly scoped `PUSH_PULL` piston-reaction override because the ordinary block-entity tag does not affect their vanilla piston reactions.
- Vanilla furnace, smoker, blast furnace, campfire, jukebox, brewing stand, beehive, bee nest, hopper, crafter, dispenser, dropper, lectern, and listed CC: Tweaked blocks are included.
- Decorated pots are deliberately not made movable; their vanilla piston-breaking behavior is retained.
- Composters are not specially handled. They are ordinary vanilla-movable blocks without a persistent block entity, so they retain their vanilla behavior unchanged.
- Lecterns (vanilla and CC: Tweaked) have their powered state cleared before the moved block state is stored in the moving piston entity. Their book data is carried by FrozenLib's block-entity serialization, without a powered interval at the destination.
- Block-entity NBT travels inside FrozenLib's `PistonMovingBlockEntity` payload. That payload is written and read with the moving piston entity, so a world save/reopen during piston transit does not depend on a static Java-side map.
- Removal side effects are suppressed for allow-listed block entities during piston movement. This prevents inventories from being dropped at the source while the serialized container is also restored at the destination.
- Hive occupants stored inside a nest/hive are serialized by vanilla and recreated relative to the hive's new position. The piston entity also stores the hive's source position; nearby bees outside the hive whose hive memory still points to the old location are retargeted to the new location after arrival.
- Jukebox block-entity state (including the song and elapsed server-side playback ticks) is carried in NBT. On arrival the normal client playback-start event is replayed at the new position. Minecraft's vanilla jukebox event has no seek-offset field, so clients restart the audible track from the beginning; the jukebox's server-side elapsed timer remains at its saved offset and still stops at the original end point. Seamless client-side seeking would require a custom client sound implementation.

## CC: Tweaked

CC: Tweaked is a compile-only compatibility target, not a required runtime dependency. The compatibility target is CC: Tweaked 1.122.0 for Minecraft 26.3 (Modrinth version ID `6Vr5Iwam`). The optional mixins are skipped when CC: Tweaked is absent.

The turtle handoff follows CC: Tweaked's own live-move implementation: the restored turtle adopts the original turtle's brain, inventory, running computer instance and command queue rather than trying to reconstruct them from NBT alone. Normal and advanced computer block entities transfer the existing server-computer identity/runtime instance as well.

## Bedrock parity

This is a Java Edition piston implementation built on FrozenLib. It does not attempt to reproduce Bedrock Edition's distinct piston limits, quasi-connectivity/redstone behavior, or every Bedrock block-movement rule.

## Test checklist

Test in a disposable world before using it on valuable builds:
1. Move a chest with items and a valid double chest using a piston; confirm the inventory only exists at the destination and both halves move together.
2. Push a chest and a shelf chain against slime and honey blocks from both sides; confirm only the connected chest half or shelf-chain members adhere.
3. Move an anvil, chipped anvil, damaged anvil, grindstone, daylight sensor, floor banner and wall banner.
4. Verify empty wall signs stay in place while signs with text or click commands move.
5. Verify decorated pots retain vanilla piston-breaking behavior and composters retain vanilla movement.
6. Move a powered vanilla lectern and CC: Tweaked lectern with books; verify they arrive already unpowered.
7. Move a hive with bees stored inside and with nearby free bees whose hive memory points to it.
8. Move a playing jukebox; verify the track restarts audibly at the destination while its server-side state retains the previous elapsed offset.
9. With CC: Tweaked installed, run active programs on basic/advanced computers and turtles, push each block, and verify the running program continues without rebooting.
10. Save and close the world while a piston is carrying a block entity, then reopen it and verify the piston finishes moving and the block entity's data remains intact.

These changes have not been game-launched in this authoring environment. A successful compile verifies mappings and bytecode linkage, not the full in-game piston lifecycle; the checklist above is still required on an actual 26.3 Fabric instance.
