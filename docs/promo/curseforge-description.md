![Dwurdy Sharks](https://media.forgecdn.net/attachments/2492/105/banner-versions-png.png)

**All the sharks, maintained.** Dwurdy Sharks fills your oceans with 32 creatures, from the Megalodon and the Great White down to krill, plus shark-tooth gear, Jagged armor and food. It is a community-maintained fork of Ben's Sharks for Minecraft 26.1.2, 1.21.1 and 1.20.1, rebuilt to run on busy servers and big modpacks.

> **Credit where it's due:** Dwurdy Sharks is an independent maintenance fork of [Ben's Sharks](https://github.com/PaoloBen/BensSharks) by benndevs / PaoloBen. It is not the original project and is not endorsed by its author. Please support the original on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/bens-sharks) and [Modrinth](https://modrinth.com/mod/bens-sharks).

> **Made with MCreator:** Ben's Sharks was created with [MCreator](https://mcreator.net/), and Dwurdy Sharks grew out of that code. We have since rewritten the generated code by hand.

## A whole ocean of life

*   **Apex predators:** Megalodon, Great White, Tiger, Bull, Mako, Blue, Thresher, Oceanic Whitetip and Greenland sharks.
*   **Reef and coast:** Blacktip Reef, Lemon, Bonnethead, Nurse, Leopard and Cookiecutter sharks, the Angelshark that hides in the sand, the Sawshark, the Barracuda, and Sea Lions that play catch on the beach.
*   **From the deep, at night:** the Goblin Shark and the Megamouth Shark.
*   **Gentle giants:** the Whale Shark and the Basking Shark, with Pilot Fish, Remora, shoals of Sardines and krill swarms around them.
*   **Odd ones:** the Axodile, the Greater Axodile, the Land Shark that burrows under the sand, and the Thalassoger.
*   **Sharks that get full:** food fills them and heals their wounds, and a full shark leaves fish and animals alone for a while. You can switch that off.
*   **Friends:** tame Nurse, Leopard and Land sharks, or hatch a Shark Minion from a mutated egg. It follows you, defends you and collects fish.
*   **Rewards:** feed a shark a bucket. Tiger sharks give teeth, threshers give you dashes through the water, basking sharks a vortex that pulls in items and experience.
*   **Gear and food:** Jagged armor, the Shark Tooth Club, Megalodon Tooth, a Spetum that lunges, the Maelstrom Bow, tridents with Seeking that hit one monster after another, Land Mine, the Shark Plush, and dishes like shark fin soup, krill noodles and krill cake.
*   **Want danger?** `/gamerule dwurdySharksAggressiveSharks true` makes the big predators hunt players. Filter feeders and tamed sharks stay passive. Off by default.

## Why it belongs in your modpack

*   **It won't melt your server.** Version 1.4.0 fixed every defect from a real production incident (CPU climbing, heap growing from 15 to 17 GB, a 2,000-entity spawn storm). In five-minute stress runs on the GameTest server, about 470 live sharks held a p95 tick time of 5 to 13 ms.
*   **Wild sharks despawn again.** The upstream 1.21 build kept every large shark loaded forever ([issue #7](https://github.com/PaoloBen/BensSharks/issues/7)). Here wild sharks despawn like vanilla water mobs, while tamed, named and bucket-released ones stay.
*   **Sharks stay in the ocean.** Natural spawns are limited to the `dwurdysharks:shark_spawning_oceans` biome tag, so no more bull sharks in rivers. Datapacks and modded biomes can extend the tag.
*   **Spawn caps that hold.** Local and whole-dimension caps for large sharks and small fish. A 2,000-attempt spawn storm settled at 8 admitted sharks.
*   **Make it your own, without code.** Every setting can be changed while the server runs with `/dwurdysharks config`, or in one commented file. See below.
*   **Shader friendly.** Sharks render correctly with shader packs such as Iris.
*   **Translated:** English, Spanish and Simplified Chinese.

## Customize it

`/dwurdysharks config` lists, explains, changes and resets every setting, in game, from the console or from a command block. It is for operators, or for anyone with the permission `dwurdysharks.config`. Some things you can decide:

*   **Land mines:** spare blocks, change the power and the fuse, or switch them off.
*   **Danger:** which species hunt players, how hard they bite, and how bleeding works.
*   **Oceans:** which species spawn, how many, by day or by night, and in which dimensions they never do.
*   **Every species:** damage, speed and maximum health.
*   **Taming, feeding and trading:** the chance to tame, the wait between feedings, and the price of the Shark Plush.
*   **Loot:** what sharks drop, or give you when fed, comes from loot tables, so a datapack can replace it.

The defaults are the normal way to play. The settings are in `dwurdysharks-server.toml`:

| Minecraft | File | What a modpack ships |
| --- | --- | --- |
| 26.1.2 and 1.21.1 | <code>config/</code> | the same file |
| 1.20.1 | <code>serverconfig/</code> inside the world folder | <code>defaultconfigs/dwurdysharks-server.toml</code> |

## Game rules

| Game rule | Default | What it does |
| --- | --- | --- |
| <code>dwurdySharksAggressiveSharks</code> | false | Big predators hunt players |
| <code>dwurdySharksLargeSharkLocalCap</code> | 24 | Max wild large sharks near a spawn point |
| <code>dwurdySharksAmbientFishLocalCap</code> | 64 | Same for krill, remora, pilot fish and sardines |
| <code>dwurdySharksSpawnCapRadius</code> | 128 | Radius for the local caps, in blocks |
| <code>dwurdySharksEnforceCapForManualSpawns</code> | true | Caps also apply to /summon, eggs and dispensers |
| <code>dwurdySharksLargeSharkGlobalCap</code> / <code>AmbientFishGlobalCap</code> | -1 | Whole-dimension cap; -1 uses the config value |

On Minecraft 26.1.2 the same rules are named <code>dwurdysharks:aggressive_sharks</code>, <code>dwurdysharks:large_shark_local_cap</code> and so on. Worlds from 1.21.1 and 1.20.1 keep their sharks, items and game rules when you move them to 26.1.2.

Full reference: [game rules](https://github.com/DurdeuVlad/dwurdy-sharks/blob/master/docs/GAMERULES.md) and [config](https://github.com/DurdeuVlad/dwurdy-sharks/blob/master/docs/CONFIG.md).

## Requirements

*   Minecraft 26.1.2 with NeoForge 26.1.2.71 or newer and [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) 5.5.1 or newer
*   Minecraft 1.21.1 with NeoForge 21.1.x and GeckoLib 4.x
*   Minecraft 1.20.1 with Forge 47.x and GeckoLib 4.x
*   Install on both the client and the server.

## Coming from Ben's Sharks?

Bring your world with you. Since version 1.7.0, worlds made with Ben's Sharks open in Dwurdy Sharks on Minecraft 26.1.2, 1.21.1 and 1.20.1.

1.  Back up your world.
2.  Remove the Ben's Sharks jar and add the Dwurdy Sharks jar. Never load both together.
3.  Start the game.

Sharks keep their names, owners and health. Blocks, items in chests and inventories, enchantments, potions, advancements and the aggressive sharks game rule come along too. You can go straight from Minecraft 1.20.1 to a newer version.

Everything up to Ben's Sharks 1.3.0 is here, including the goblin shark, thresher shark and sea lion. Only the Silverfish item of 1.2.4, which only creative mode had, is lost. If you already opened the world with an older Dwurdy Sharks on 1.21.1 or 26.1.2, start again from your backup. Once opened here, a world can't go back to Ben's Sharks.

Coming from Dwurdy Sharks 1.4.0 or older? Version 1.4.1 gave every game rule the `dwurdySharks` prefix, so set your own values again under the new names.

License: LGPL-3.0, the same as the original. Free to include in any modpack.

Source: [GitHub](https://github.com/DurdeuVlad/dwurdy-sharks) · Changelogs: [GitHub releases](https://github.com/DurdeuVlad/dwurdy-sharks/releases)

***

Found a bug, or have an idea for this mod? Tell us in the [Dwurdy Workshop Discord](https://discord.gg/JEEffxDDMW), where we maintain it. Developers, testers, 3D modellers and 2D artists are welcome, and any help is appreciated.

We also maintain: [Create: Contour](https://www.curseforge.com/minecraft/mc-mods/create-contour), [Dawnmine](https://www.curseforge.com/minecraft/mc-mods/dawnmine), [Dungeon World](https://www.curseforge.com/minecraft/mc-mods/dungeon-world), [Gatehouse](https://www.curseforge.com/minecraft/mc-mods/gatehouse), [HeapHammer](https://www.curseforge.com/minecraft/mc-mods/heaphammer), [ItemGraph](https://www.curseforge.com/minecraft/mc-mods/itemgraph), [Lifepath](https://www.curseforge.com/minecraft/mc-mods/lifepath), [Straja](https://www.curseforge.com/minecraft/mc-mods/straja), [StoryNPCs](https://www.curseforge.com/minecraft/mc-mods/storynpcs).
