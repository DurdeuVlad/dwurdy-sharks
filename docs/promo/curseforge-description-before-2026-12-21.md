# Dwurdy Sharks

Sharks and other marine mobs for NeoForge 1.21.1, based on Ben's Sharks. This is a community-maintained fork that keeps the mod working on current versions.

> **Attribution:** Dwurdy Sharks is an independent maintenance fork of [Ben's Sharks](https://github.com/PaoloBen/BensSharks) by benndevs / PaoloBen. It is not the original project, and the original author has not endorsed it. Please credit and support the original on [Modrinth](https://modrinth.com/mod/bens-sharks) and [CurseForge](https://www.curseforge.com/minecraft/mc-mods/bens-sharks).

## What it adds

*   26 registered marine entity types: 23 living or hostile marine mobs plus projectile and particle helpers. They include the Great White, Megalodon, Basking Shark, Axodile, Barracuda, Krill and Land Shark.

*   Shark-tooth items and weapons.

*   Jagged armor.

*   A Shark Plush for your base.

*   Food and cooking items made from the mod's marine life.

*   A fix for the upstream 1.21.x persistent-shark bug ([issue #7](https://github.com/PaoloBen/BensSharks/issues/7)). Wild sharks now despawn normally, and tamed sharks still persist.

## New in 1.3.0

*   **aggressiveSharks gamerule.** Off by default. When on, large predatory sharks (great white, bull, tiger, mako, megalodon and others) hunt players. Filter feeders and tamed sharks stay passive. Turn it on per world with `/gamerule aggressiveSharks true`.

*   Effect descriptions for the nine custom mob effects, shown on the effects screen and in potion tooltips.

*   Simplified Chinese translation (`zh_cn`) covering all 157 lang keys.

*   Sharks now render in the cutout pass. This fixes invisible sharks above water with shader packs such as Iris "makeup-ultrafast".

*   Tamed sharks no longer beach themselves while following their owner. They only path through water.

## Requirements

*   Minecraft 1.21.1

*   [NeoForge 21.1.x](https://neoforged.net/)

*   [GeckoLib 4.x](https://www.curseforge.com/minecraft/mc-mods/geckolib), required

*   Java 21

Only NeoForge 1.21.1 is verified. Do not use these instructions with another Minecraft version or loader.

## Installation

1.  Install Minecraft 1.21.1 with NeoForge 21.1.x.

2.  Install GeckoLib 4.x for the same Minecraft version.

3.  Put the Dwurdy Sharks jar for 1.21.1 in your `mods` folder.

4.  Start the game.

## Migrating from Ben's Sharks (1.3.0)

Dwurdy Sharks 1.3.0 uses its own mod ID, `dwurdysharks`, instead of `benssharks`. Worlds saved with Ben's Sharks or Dwurdy Sharks 1.2.8 and older contain `benssharks:*` entity, item, block, effect and sound IDs that 1.3.0 cannot load. Those objects will be missing if you open an old world on 1.3.0. There is no automatic migration in this release.

1.  Back up your world first.

2.  Remove the Ben's Sharks jar (or Dwurdy Sharks 1.2.x) and add the new jar. Never load both together.

3.  To keep an existing world intact, stay on a `benssharks`\-ID build: Dwurdy Sharks 1.2.7 from [GitHub Releases](https://github.com/DurdeuVlad/dwurdy-sharks/releases), or Ben's Sharks itself. Or start a new world on 1.3.0.

## Links

*   Source: [https://github.com/DurdeuVlad/dwurdy-sharks](https://github.com/DurdeuVlad/dwurdy-sharks)

*   Releases and changelogs: [https://github.com/DurdeuVlad/dwurdy-sharks/releases](https://github.com/DurdeuVlad/dwurdy-sharks/releases)

*   Original source: [https://github.com/PaoloBen/BensSharks](https://github.com/PaoloBen/BensSharks)

*   Original on Modrinth: [https://modrinth.com/mod/bens-sharks](https://modrinth.com/mod/bens-sharks)

*   Original on CurseForge: [https://www.curseforge.com/minecraft/mc-mods/bens-sharks](https://www.curseforge.com/minecraft/mc-mods/bens-sharks)

License: LGPL-3.0, the same as the original.

***

Found a bug, or have an idea for this mod? Tell us in the [Dwurdy Workshop Discord](https://discord.gg/JEEffxDDMW), where we maintain it. Developers, testers, 3D modellers and 2D artists are welcome, and any help is appreciated.

We also maintain: [Create: Contour](https://www.curseforge.com/minecraft/mc-mods/create-contour), [Dawnmine](https://www.curseforge.com/minecraft/mc-mods/dawnmine), [Dungeon World](https://www.curseforge.com/minecraft/mc-mods/dungeon-world), [Gatehouse](https://www.curseforge.com/minecraft/mc-mods/gatehousemc), [HeapHammer](https://www.curseforge.com/minecraft/mc-mods/heaphammer), [ItemGraph](https://www.curseforge.com/minecraft/mc-mods/itemgraph), [Lifepath](https://www.curseforge.com/minecraft/mc-mods/lifepath), [Straja](https://www.curseforge.com/minecraft/mc-mods/straja).
