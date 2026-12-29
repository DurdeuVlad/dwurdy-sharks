---
title: Modpacks and datapacks
description: "Ship your own settings, choose who lives in which ocean and what a shark gives you."
keywords: [datapack, loot table, tag, biome modifier, modpack, defaultconfigs, prey, spawn weight]
---
## Settings in a modpack

| Minecraft | Put your file here |
|---|---|
| **26.1.2 and 1.21.1** | `config/dwurdysharks-server.toml` |
| **1.20.1** | `defaultconfigs/dwurdysharks-server.toml` |

Write only what you want to change. The rest gets its normal value. A number that is too high or too low becomes the nearest one that is allowed, and the log says so.

## What a shark gives and drops

These are loot tables. Put your own file in a datapack at `data/dwurdysharks/loot_table/`. On 1.20.1 the folder is `loot_tables`.

| Loot table | When it is used |
|---|---|
| `gameplay/feeding/<id>` | A player feeds that shark. Works for all that take a bucket, also for those that give no item now. |
| `gameplay/digging/angelshark` | A fed angelshark digs |
| `gameplay/kills/<id>` | A mako, megalodon or whitetip kills something |
| `entities/<id>` | The animal dies. Sharks have no table, but you can add one. |
| `chests/illager_shark_goods` | What pillager outposts and woodland mansions add to their chests: 1 in 5 a Mutated Egg, 2 in 5 one to three Shark Fins |

This makes a mako give two diamonds. Save it as `data/dwurdysharks/loot_table/gameplay/feeding/mako_shark.json`:

```json
{
  "type": "minecraft:gift",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "minecraft:diamond",
          "functions": [{ "function": "minecraft:set_count", "count": 2 }]
        }
      ]
    }
  ]
}
```

## Who hunts whom

Every hunter has a tag for entity types: `dwurdysharks:<id>_prey`. Take players out of the axodile's list and it leaves them alone. To replace the whole list, set `"replace": true` in your file.

| Tag for entity types | Who is in it |
|---|---|
| `dwurdysharks:<id>_prey` | What this animal hunts. There is also `guardian_prey` and `dolphin_prey`. |
| `dwurdysharks:causes_bleeding` | Whose bite makes you bleed |
| `dwurdysharks:smells_blood` | Who comes when someone bleeds |
| `dwurdysharks:hunts_sea_lions` | Who makes sea lions flee onto land |
| `dwurdysharks:has_stomach` | Who can be full |

## Where they live

| Tag | What it decides |
|---|---|
| `dwurdysharks:shark_spawning_oceans` (biomes) | What counts as ocean. All biomes in `#minecraft:is_ocean` are in it, so oceans of other mods work by themselves. |
| `dwurdysharks:shallows` (biomes) | Shores for leopard sharks |
| `dwurdysharks:sea_lions_spawn_on` (blocks) | Ground for sea lions |
| `dwurdysharks:angelshark_burrows_in` (blocks) | Ground in which angelsharks hide and dig |
| `dwurdysharks:shark_minion_collects` (items) | What a shark minion picks up |
| `dwurdysharks:no_thresher_dash` (items) | Items that never start a dash |

How often each animal appears is in the biome modifiers of the mod. For less of one kind you need no datapack: `/dwurdysharks config set spawning.chancePercent.krill 50`.

## Take something out

To remove an item, remove its recipe. The land mine is `dwurdysharks:land_mine_recipe`, the spetum `dwurdysharks:spetum_recipe`, the Maelstrom Bow `dwurdysharks:seeking_arrow_recipe`.
