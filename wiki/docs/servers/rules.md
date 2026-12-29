---
title: Game rules
description: "Make sharks hunt players, and set how many may live in one place. Each world has its own rules."
keywords: [gamerule, aggressive, cap, limit, spawn limit, hunt players, dwurdySharksAggressiveSharks]
---
Game rules apply at once and belong to one world. Operators set them in the chat, and without a slash in the console.

## Aggressive sharks

```
/gamerule dwurdySharksAggressiveSharks true
```

Normally this is `false`. With `true`, 18 species hunt players on sight: great white, bull, tiger, mako, bonnethead, blacktip reef, lemon, cookiecutter, megalodon, blue, Greenland, oceanic whitetip, nurse, goblin, leopard, sawshark and thresher sharks, and barracudas. Tame ones never hunt their owner.

Whale, basking and megamouth sharks, angelsharks, sea lions, small fish, land sharks and shark minions stay calm. Axodiles, greater axodiles and thalassogers hunt players either way.

**Take a species out.** Great whites stay calm, the others hunt:

```
/dwurdysharks config set behavior.huntsPlayers.greatwhiteshark false
```

**Give players more or less time to flee.** Sharks see twice as far with `2`, half as far with `0.5`:

```
/dwurdysharks config set behavior.aggroFollowRangeMultiplier 0.5
```

## How many may live in one place

| Game rule | Normal | What it does |
|---|---|---|
| `dwurdySharksLargeSharkLocalCap` | `24` | The most big animals within the radius |
| `dwurdySharksAmbientFishLocalCap` | `64` | The most krill, remoras, pilot fish and sardines within the radius |
| `dwurdySharksSpawnCapRadius` | `128` | The radius in blocks |
| `dwurdySharksLargeSharkGlobalCap` | `-1` | The most big animals in the whole dimension. `-1` takes the number from the settings, `0` means no limit. |
| `dwurdySharksAmbientFishGlobalCap` | `-1` | The same for the small ones |
| `dwurdySharksEnforceCapForManualSpawns` | `true` | `/summon`, spawn eggs and dispensers stop at the limit too |

Tame, named and bred animals and those from a bucket never count and are never refused.

**A spawn egg does nothing?** You reached a limit. Set `dwurdySharksEnforceCapForManualSpawns` to `false`, for example while you build an aquarium.

## On Minecraft 26.1.2

There the rules have other names:

| Up to 1.21.1 | On 26.1.2 |
|---|---|
| `dwurdySharksAggressiveSharks` | `dwurdysharks:aggressive_sharks` |
| `dwurdySharksLargeSharkLocalCap` | `dwurdysharks:large_shark_local_cap` |
| `dwurdySharksAmbientFishLocalCap` | `dwurdysharks:ambient_fish_local_cap` |
| `dwurdySharksSpawnCapRadius` | `dwurdysharks:spawn_cap_radius` |
| `dwurdySharksLargeSharkGlobalCap` | `dwurdysharks:large_shark_global_cap` |
| `dwurdySharksAmbientFishGlobalCap` | `dwurdysharks:ambient_fish_global_cap` |
| `dwurdySharksEnforceCapForManualSpawns` | `dwurdysharks:enforce_cap_for_manual_spawns` |
