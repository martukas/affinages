# What we changed, and why

Every way Affinages differs from SevTech: Ages 3.2.3.

## PneumaticCraft's in-game manual is on

`config/pneumaticcraft/thirdparty.cfg`: `igwmod` from `false` to `true`

PneumaticCraft can't be figured out in the game without it. The robotic assembly machines, for example, have no screens that explain them, and
pressing I on them opened an empty page. The manual explains the concepts, such as how to place those machines.

Its recipes don't always match this pack. That is no reason to leave it off: everyone looks up recipes in JEI anyway, and the books of
several other mods in the pack are far more misleading.

## The Mineralis mantle reaches 20 blocks

`config/astralsorcery.cfg`: `mineralisHighlightRange` from `8` to `20`

20 is Astral Sorcery's own default. 8 was the default when SevTech first added its configs in 2017; Astral raised it to 20 by April 2018, and
SevTech's file kept the old number.

We follow the mod's default here, not whatever is most useful: by that measure we would be raising every other number too. It is not a
strong balance setting either, since it is local and each player's own game decides it. The mantle is also an advanced recipe, so this
gives nobody godlike powers early in the game.

## Animalium's bears don't spawn

`config/incontrol/spawn.json`: a rule at the top denies `animalium:bear`

They spawn in the daytime, in open and closed areas, no matter how well lit, so a base can't be protected from them. Early in the game they are a
genuine hazard. Later they are only a nuisance and a stressful scare, with no especially useful drops.

Primal Core's black and brown bears are not affected.

For now this holds for the whole game, including the early ages. We would rather let players switch the bears off themselves, through the game;
see [IDEAS.md](IDEAS.md).

## Mantle specks can be switched off

Our own mod, Affinages Fixes ([fixes/](fixes/README.md))

Flying with the Vicio mantle wraps your legs in a cloud of specks. It is extremely annoying: when you look down, it blocks the view of the
terrain and of the enemies you are aiming at.

Astral Sorcery's own setting for this, `particleAmount`, is too blunt. It also hides the lights placed with the wand, so they can't be found and
removed, and the ore highlight of the Mineralis mantle. So we change only the specks and leave the rest of Astral alone.

Each player chooses, in the game:

| Command | What it controls |
|---|---|
| `/mantle fly <setting>` | the thick cloud while flying or gliding with the Vicio mantle |
| `/mantle walk <setting>` | the few specks that every mantle has the rest of the time |
| `/mantle` | shows the current settings |

| Setting | Your own specks | Other players' specks |
|---|---|---|
| `on` | shown | shown |
| `off-me` | hidden | shown |
| `off-all` | hidden | hidden |

Both start at `on`, which is Astral's normal look. The choice only affects what you see, and the game remembers it.

## Yoyos updated, so that a thrown yoyo is visible

`mods/yoyos.pw.toml`: Yoyos from 1.3.0.21 to 1.3.3.25

With the other hand empty, a thrown yoyo was invisible. The author fixed this right after the version that SevTech ships. We take the latest version for
Minecraft 1.12.2, and found no mechanical or balance conflicts with SevTech.

## The Transmutator burns buckets of liquid coralium

Our own mod, Affinages Fixes ([fixes/](fixes/README.md))

The recipe list shows a bucket of liquid coralium as fuel for AbyssalCraft's Transmutator, but it didn't burn. Now it does, and the empty bucket is given back.

The author fixed this in AbyssalCraft 1.11.0. That version also changes progression, so we take only this fix and stay on the version that SevTech ships.

## The Storage Request Table stays open

Our own mod, Affinages Fixes ([fixes/](fixes/README.md))

The table's window closed by itself when someone else opened or closed a chest that touches the storage network. No version of Simple Storage Network
fixes this for packs with Fast Workbench, so we do.

## Big doors

`mods/adoorable.pw.toml`: our own mod, Adoorable

Normal doors are too small for big openings.
