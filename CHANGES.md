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
