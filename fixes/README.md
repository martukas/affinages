# Affinages Fixes

A small mod with our fixes to other mods in the pack. What each fix does for the player, and why, is in [CHANGES.md](../CHANGES.md). This page is about
the code.

The other mods' jars stay as their authors published them. The fixes change their code while the game loads it.

## The fixes

| Fix | Changes | Runs on |
|---|---|---|
| Mantle specks | Astral Sorcery: `CapeArmorEffect.playConstellationCapeSparkles` (walking) and `CapeEffectVicio.playVicioElytraSparkles` (flying) | players only |
| Transmutator fuel | AbyssalCraft: `TileEntityTransmutator.getItemBurnTime` | server and players |
| Request Table stays open | Simple Storage Network: `ContainerFastRequest.canInteractWith` | server (and single player) |

**Mantle specks:** each of the two methods gets one check at its start: if this player's specks are hidden, return. The change is made in
`core/MantleSpecksTransformer`; the settings and the command are in `mantle/`. The settings are saved in `config/affinages_fixes.cfg`, which is not
part of the pack, so updates never reset them. A server has no drawing code, so nothing is changed there.

**Transmutator fuel:** AbyssalCraft recognises its fuel bucket by comparing the whole item with a stored copy, hidden data included. Other mods in the
pack, Astral Sorcery among them, attach hidden data to items, so the two never match. `core/TransmutatorFuelTransformer` replaces that comparison:
`transmutator/BucketFuel` asks whether it is the same kind of bucket with the same liquid. This is the check that AbyssalCraft's author introduced in
1.11.0, except that there it accepts every fluid container. We accept only the bucket, because the machine can't empty other containers properly: a full
Immersive Engineering jerrycan would burn for ten buckets and lose one.

**Request Table stays open:** when a block next to the storage network changes, for example a chest being opened, the whole network forgets its master for up to a
tick. The table's window has two versions, and the one for packs with Fast Workbench closes when it finds no master.
`core/RequestTableTransformer` makes it skip that refresh and stay open. The mod's author made this change to the ordinary window in 1.7.5, but not to this one.

## When a mod is updated

A fix depends on the exact code of the mod it changes. When the pack gets a new version of that mod, change the version in
`gradle/scripts/dependencies.gradle` too and run the tests: they apply the fixes to the real jar. If a method is no longer there, the game still
starts, the fix does nothing, and the log says so.

## Building

    ./gradlew build

This also runs the tests. It needs a recent Java to run Gradle, and downloads the rest by itself. The mod is `build/libs/affinages_fixes-<version>.jar`; the
one ending in `-dev` is only for development.

The build files come from [CleanroomMC's template](https://github.com/CleanroomMC/ForgeDevEnv), under the MIT licence in [gradle/LICENSE](gradle/LICENSE).
Our own code is GPL-3.0, like the rest of the repository.
