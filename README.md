# Dwurdy Sharks

> **All the sharks. Maintained.**

<p align="center">
  <img src="assets/dwurdy-sharks-banner.png" alt="Dwurdy Sharks underwater banner" width="960">
</p>

<p align="center">
  <a href="https://github.com/DurdeuVlad/dwurdy-sharks/releases"><img src="https://img.shields.io/github/v/release/DurdeuVlad/dwurdy-sharks?display_name=tag&label=release&color=0f8a8a" alt="Latest release"></a>
  <a href="https://github.com/DurdeuVlad/dwurdy-sharks/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/DurdeuVlad/dwurdy-sharks/ci.yml?branch=1.20.1&label=build&color=2ea44f" alt="Build status"></a>
  <a href="https://github.com/DurdeuVlad/dwurdy-sharks/blob/master/LICENSE"><img src="https://img.shields.io/badge/license-LGPL--3.0-2f81f7" alt="LGPL-3.0"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.20.1-5B8731" alt="Minecraft 1.20.1">
  <img src="https://img.shields.io/badge/Forge-47.1%2B-e16b2f" alt="Forge 47.1+">
</p>

<p align="center">
  <a href="#download">Download</a> ·
  <a href="#why-the-fork">Why this fork?</a> ·
  <a href="#features">Features</a> ·
  <a href="#migration">Migration</a> ·
  <a href="#build">Build</a> ·
  <a href="#contributing">Contributing</a>
</p>

Dwurdy Sharks is a community maintenance fork of **[Ben's Sharks](https://github.com/PaoloBen/BensSharks)** by **benndevs / PaoloBen** for Minecraft 1.20.1 and Forge. (This is the `1.20.1` branch; the 1.21.1 NeoForge build lives on `master`.) It keeps the original ocean adventure alive while fixing a serious entity-persistence bug that could leave every large shark permanently loaded and leak server memory.

> **Respect the source.** Dwurdy Sharks is an independent fork and is not endorsed or sponsored by benndevs / PaoloBen. The original project and its creative work remain credited to the original author.

| 🌊 Deep-sea content | 🛠️ Maintained lifecycle | 🔁 Safe upgrade path |
| --- | --- | --- |
| 32 sea creatures, shark-tooth gear, armor, plushies, and food | Wild sharks despawn normally; tamed sharks still persist | Opens worlds made with Ben's Sharks |

## Download

This branch builds **Dwurdy Sharks 1.7.0 for Minecraft 1.20.1 + Forge**. Get the jar (`dwurdysharks-1.7.0+mc1.20.1-forge.jar`) from [CurseForge](https://www.curseforge.com/projects/1693295) (pick the 1.20.1 Forge file) and place it in your instance or server's `mods/` folder together with GeckoLib.

| Target | Status |
| --- | --- |
| Minecraft 1.20.1 | ✅ Verified (GameTests + real dedicated server + client) |
| Forge 47.1.0 to 47.4.x | ✅ Verified on 47.1.0 and 47.4.32 |
| GeckoLib 4.4.9 to 4.8.x (Forge 1.20.1) | ✅ Required, verified on 4.4.9 and 4.8.6 |
| Java | 17 or newer |

Looking for Minecraft 1.21.1 NeoForge? Use the `master` branch and the 1.21.1 file on CurseForge.

## Why the fork?

Ben's Sharks is a great foundation, but the upstream 1.21.x build had a serious lifecycle problem: large wild sharks were made permanently persistent. On a long-running server, that meant sharks could accumulate instead of being cleaned up by normal despawning rules.

Dwurdy Sharks keeps the original content and compatibility surface while restoring the behavior players expect:

- **Wild sharks can despawn again.**
- **Tamed sharks still persist.**
- **Runs under its own `dwurdysharks` mod ID since 1.3.0.**
- **The fix tracks upstream [issue #7](https://github.com/PaoloBen/BensSharks/issues/7).**

## Features

### 🆕 New in 1.7.0: everything Ben's Sharks 1.3.0 has

- **Eight more animals.** The **angelshark** hides in the sand and digs up treasure for a fish bucket. **Goblin** and **megamouth sharks** rise from the deep at night. **Leopard sharks** can be tamed with raw cod and carried in a bucket. The **thresher shark** whips its prey with its tail, and pays for a fish bucket with charges to dash through the water. **Sawsharks**, **sea lions** that play catch with what you drop, and shoals of **sardines** fill the rest.
- **Shark minions** hatch from thrown mutated eggs. Tame one with raw cod: it follows and defends you, collects fish, and gives you a fish bucket for an empty one.
- **Seeking**, a trident enchantment: one throw hits several monsters in a row. The **spetum** lunges, or dashes with Riptide, and the **Maelstrom Bow** takes Power, Punch, Flame and Infinity.
- **Vortex** from basking sharks pulls items and experience in the water to you. **Mega Mouth** from megamouth sharks lets you eat and drink in one gulp.
- **Livelier old friends:** makos leap out of the water, axodiles leap on land, greater axodiles roll into you, stranded sharks flop, whale sharks breed, and guardians hunt sharks.

### 🧭 New in 1.5.0

- **Friendlier to modpacks**: pillager outposts and woodland mansions keep their own loot, sharks spawn in modded oceans, and parasites, buckets and hatchlings work even with natural spawns off.
- **Frenzy fixed**: it no longer permanently changes a player's or shark's swim speed, and worlds damaged by older versions repair themselves.
- **Buckets behave like vanilla fish buckets**, including in dispensers, and remember health and name tags.
- **Clearer in game**: item tooltips say what to do with each odd item, and recipes unlock in the recipe book.
- Full list: [release notes](docs/releases/v1.5.0-mc1.20.1.md).

### 🎛️ Make it your own

281 settings, and `/dwurdysharks config` to change them in game or from the console without a restart. Turn off block damage from land mines, bleeding, taming or feeding, choose which species spawn or hunt players, and set damage, speed and health per species. What sharks drop and give is in loot tables. All of it, with defaults: [config guide](docs/CONFIG.md).

### 🎣 Feed the sharks

Killing a shark drops nothing. Craft a **Fish Bucket** (or a **Krill Bucket** for filter feeders) and right-click a shark with it: tiger sharks give teeth, blue sharks give turtle scutes, Greenland sharks give the Tide armor trim and an axoscute, threshers give dash charges, and great whites, makos, basking sharks, megamouths and Megalodon give powerful effects. Most sharks are hungry again after five minutes.

### 🦈 A whole ocean of trouble

Explore an expanded marine roster including **Great White**, **Megalodon**, **Basking Shark**, **Axodile**, **Barracuda**, **Krill**, **Land Shark**, and more: 32 creatures in all, every one of Ben's Sharks 1.3.0.

### ⚔️ Shark-tooth gear

Turn the deep's most dangerous trophies into equipment and collectibles:

- Shark-tooth weapons, including the **Shark Tooth Club** and **Megalodon Tooth**
- **Jagged Armor**
- **Shark Plush**
- Food and cooking items made from the mod's marine life

### 🧹 Better server hygiene

The fork fixes the persistent-shark despawn regression without changing the intended taming behavior. That means a livelier ocean, fewer permanently loaded wild entities, and a cleaner long-running server.

## Migration

### From Ben's Sharks

Dwurdy Sharks 1.7.0 and newer open worlds made with **Ben's Sharks**, on Minecraft 1.20.1, 1.21.1 and 26.1.2. A Minecraft 1.20.1 world can go straight to a newer Minecraft version.

1. Stop the game or server and make a world backup.
2. Remove the Ben's Sharks jar from `mods/`. Never load both jars at the same time.
3. Add the Dwurdy Sharks jar and keep GeckoLib.
4. Launch normally.

**What comes along:** sharks with their names, owners and health, placed blocks and what is inside them, items in chests, inventories, shulker boxes and bundles, enchantments including Serrated, potions and effects, the aggressive sharks game rule, and the advancements of players.

**What is lost:** only the Silverfish item of 1.2.4, which only creative mode had. A few sharks had more health, damage or speed in Ben's Sharks 1.3.0 and get ours; `/dwurdysharks config set damage.bensSharksStats true` brings those values back.

**Good to know**

- Use a world, or a backup, that was not opened with Dwurdy Sharks 1.3.0 to 1.6.0 on Minecraft 1.21.1 or 26.1.2. Those versions already dropped the old sharks and items from the places you visited.
- An opened world is saved under our names, so it can't go back to Ben's Sharks. That is what the backup is for.
- Tested with worlds from Ben's Sharks 1.1.3, 1.2.4.9, 1.2.6, 1.2.7.1 and 1.3.0. The very first versions, 1.0.0 and 1.0.1, used another mod ID and are not supported.

## Requirements

- Minecraft **1.20.1**
- **Forge 47.1 or newer** (47.x)
- **GeckoLib 4.4 or newer** (4.x for Forge 1.20.1)
- Java 17 or newer

The verified targets are Forge 1.20.1 (this branch) and NeoForge 1.21.1 (`master`). See [docs/VERSIONS.md](docs/VERSIONS.md) for the version-branch and support policy. Future launcher listings should only advertise a Minecraft 1.12.x-or-newer target after that target has been built and tested.

## Build

Use the included Gradle wrapper from the repository root:

```text
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

The build needs JDK 17 (Gradle downloads it through the toolchain if missing). The release jar is written to `build/libs/` (`dwurdysharks-<version>+mc1.20.1-forge.jar`); `build/devlibs/` holds the unobfuscated development jar, which does not run in a normal Forge install. See [docs/TESTING.md](docs/TESTING.md) for the GameTest suite and the production-server checks.

## Contributing

Pull requests are welcome. Keep changes focused, preserve the original mod's attribution and LGPL-3.0 licensing, and include:

- the problem and intended behavior;
- the files or version branch affected;
- the checks or live tests you ran.

Please avoid changing the `dwurdysharks` mod ID or breaking existing world compatibility without a clear migration plan. Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

## Credits

Dwurdy Sharks is maintained by the community as a respectful continuation of **Ben's Sharks**.

- Original author: **benndevs / PaoloBen**
- Original repository: [PaoloBen/BensSharks](https://github.com/PaoloBen/BensSharks)
- Original Modrinth page: [Ben's Sharks](https://modrinth.com/mod/bens-sharks)
- Original CurseForge page: [Ben's Sharks](https://www.curseforge.com/minecraft/mc-mods/bens-sharks)
- Made with **[MCreator](https://mcreator.net/)**: Ben's Sharks was created with it, and Dwurdy Sharks grew out of that code. The generated code has since been rewritten (the `com.dwurdy.sharks` package).

## License

Dwurdy Sharks is licensed under **[LGPL-3.0](LICENSE)**, the same license used by the upstream project.
