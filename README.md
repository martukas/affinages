<!-- icon.png was generated with Google Gemini -->
<img src="icon.png" align="right" width="110" alt="">

# Affinages

A modified version of the [SevTech: Ages](https://www.curseforge.com/minecraft/modpacks/sevtech-ages) 3.2.3 modpack for Minecraft 1.12.2.
Unofficial, not affiliated with its authors.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

SevTech: Ages is by Darkosto and the DarkPacks team: https://github.com/DarkPacks/SevTech-Ages

**Status:** trial version, tested in single player, not yet on a server.

## What is SevTech's and what is ours

The first commit is the baseline. It installs the same mods, configs and scripts as the official SevTech: Ages 3.2.3, with the same
default settings. Only the way it is delivered is ours:

- The mods are listed as links, not included (see below).
- `pack.toml` carries our own name and version.
- This README, the licence and the git and packwiz settings are added.

Every later change is deliberate. [CHANGES.md](CHANGES.md) lists them all, with the reasons. To see the files themselves: `git diff v0.1.0 main`.

## How it works

The pack is in [packwiz](https://packwiz.infra.link/) format. Players and the server run
[packwiz-installer](https://github.com/packwiz/packwiz-installer), which reads the pack from this repository and downloads whatever is new
or changed.

| Path | What it is |
|---|---|
| `pack.toml` | name, version, Minecraft and Forge versions |
| `index.toml` | every file of the pack with its checksum; generated, never edited by hand |
| `mods/*.pw.toml` | one small text file per mod: where to download the jar, and its checksum |
| `dev` | the script that makes a release, and how to use it; not part of what players download |
| `fixes` | the source of our own mod with fixes to other mods; not part of what players download. See [fixes/README.md](fixes/README.md) |
| `config`, `scripts`, `resources`, `oresources`, `structures`, `fontfiles`, `journeymap` | copied into the game folder as they are |

### Where the jars come from

There are no mod jars in this repository.

| Jars | Source |
|---|---|
| 253 mods | CurseForge |
| Nutrition, SevTweaks NPC | their authors' GitHub releases |
| Galacticraft (3 jars) | uploaded to our [v0.1.0 release](https://github.com/martukas/affinages/releases/tag/v0.1.0) |
| Adoorable and Affinages Fixes, our own mods | uploaded to our release |
| Ferdinand's Flowers | by hand, once per machine: CurseForge blocks automatic downloads of it |

SevTech ships Galacticraft, Nutrition and SevTweaks NPC inside its own zip, where the installer cannot reach them. That is why they
have separate links here. The Galacticraft jars are unaltered, as its licence requires. A jar is uploaded only once: later versions keep
linking to the release where it first appeared.

### Versions

- Each version is a tag, such as `v0.1.0`, and never changes once published.
- `main` is where we work. It may be unfinished.
- `live` is the branch players follow. It points at the version the server is running.
- The server is updated on purpose, to a named tag, after a world backup. `live` moves only after that, so players and server stay on the
  same version.

Numbering: the last number changes for settings and fixes, the middle one when mods are added or updated, the first for something big, such
as removing a mod. Versions before 1.0.0 are trials.

## Making a change

1. Edit the files, or add a mod with packwiz.
2. Run `packwiz refresh` ([how to get packwiz](dev/README.md#what-you-need)). It updates the checksums; without it, installing fails.
3. Describe the change and the reason for it in `CHANGES.md`.
4. Commit everything together, including `index.toml` and `pack.toml`.

Making a release: see [dev/README.md](dev/README.md).

Keep in mind:

- **Don't change line endings.** Checksums cover every byte. `.gitattributes` stops git from converting them; some editors still do.
- **Don't drop a SevTech file from the pack to get its default back.** The installer deletes dropped files. Ship SevTech's version instead.
- **A player's edits to a pack file last only until the pack changes that file.** Files marked `preserve = true` in `index.toml` are installed
  once and then left alone.
- **Going back to an older version does not undo the world.** Blocks and items of a removed mod are lost, so restore a backup.

## Licence

GPL-3.0, like SevTech: Ages; see [LICENSE](LICENSE). The mods belong to their authors and have their own licences.
