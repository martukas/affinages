# Affinages

A Minecraft 1.12.2 modpack in packwiz format, based on SevTech: Ages 3.2.3. The repository holds text only: the mod list, configs, scripts, and the source of one small mod of our own.

Read first: [README.md](README.md) for how the pack works and how to change it, [CHANGES.md](CHANGES.md) for every difference from SevTech and its reason.
For releases [dev/README.md](dev/README.md), for our own mod [fixes/README.md](fixes/README.md).

## Commands

    dev/tools/packwiz refresh              after any change to a pack file; updates index.toml and pack.toml
    cd fixes && ./gradlew build            builds our mod and runs its tests
    python dev/release.py check <version>  looks at everything for a release, changes nothing

## Rules

- **Discuss before changing.** The pack is a set of deliberate decisions. Don't add, remove or rebalance anything that wasn't asked for.
- **One change, one commit:** the files, the refreshed index and the entry in `CHANGES.md` together. The entry gives the reason, not only what changed.
- **Never edit `index.toml` by hand,** and don't change line endings: the checksums cover every byte.
- **Don't delete a SevTech file to get its default back.** The installer removes dropped files from the player's game. Restore SevTech's version instead.
- **A new file that players shouldn't get** needs a line in `.packwizignore`, otherwise it becomes part of the pack.
- **No jars in git.** They are linked from `mods/`, or attached to a release.
- **Releases only with `dev/release.py`.** A published version never changes; a mistake is corrected in the next one.
- **A bug in a mod:** look for the author's own fix first. If the update brings unwanted changes, make the smallest possible fix in `fixes/`. Never alter another mod's jar.
- **Nothing about a particular server, player or computer** goes into this repository.

## Where things are in the scripts

SevTech's CraftTweaker scripts are in `scripts/crafttweaker`; load order is explained in `scripts/NOTES.md`.

| Path | What it decides |
|---|---|
| `staging/itemsAndRecipes/mods/<mod>.zs` | the age in which each item unlocks |
| `staging/itemsAndRecipes/modId.zs` | mods that unlock as a whole |
| `recipes/mods/<mod>.zs` | crafting and furnace recipes |
| `integrations/mods/` | recipes of machines, and loot |

Ages are called stages in the scripts: `stageZero` to `stageFive`, and `stageTutorial` before them.
