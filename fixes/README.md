# Affinages Fixes

A small mod with our fixes to other mods in the pack. What each fix does for the player, and why, is in [CHANGES.md](../CHANGES.md). This page is about
the code.

The other mods' jars stay as their authors published them. The fixes change their code while the game loads it.

## The fixes

| Fix | Changes | Runs on |
|---|---|---|
| Mantle specks | Astral Sorcery: `CapeArmorEffect.playConstellationCapeSparkles` (walking) and `CapeEffectVicio.playVicioElytraSparkles` (flying) | players only |

**Mantle specks:** each of the two methods gets one check at its start: if this player's specks are hidden, return. The change is made in
`core/MantleSpecksTransformer`; the settings and the command are in `mantle/`. The settings are saved in `config/affinages_fixes.cfg`, which is not
part of the pack, so updates never reset them. A server has no drawing code, so nothing is changed there.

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
