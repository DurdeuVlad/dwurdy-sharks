# Server configuration

Everything on this page can be changed in three ways, without touching code:

1. **By command**, in game or from the console, while the server runs: `/dwurdysharks config`.
2. **In the file** `config/dwurdysharks-server.toml`. A copy in `<world>/serverconfig/` wins for that
   world. The file is written on the first start, and an edit counts as soon as it is saved.
3. **In the settings screen** in singleplayer: open a world, then Mods, Dwurdy Sharks, Config, World
   settings. Minecraft can't show this screen while you are connected to a server; use the command there.

**Modpack makers:** put your own `config/dwurdysharks-server.toml` into the pack. Keys you leave out get
their default. A number that is too high or too low becomes the nearest one allowed, anything else that
doesn't fit goes back to its default. The log warns about it and the old file is kept as a `.bak` copy.

Every default is how the mod has always played, so an update changes nothing by itself.

## The command

| Command | What it does |
|---|---|
| `/dwurdysharks config` | All groups, and every setting that differs from its default |
| `/dwurdysharks config list landMine` | All settings of one group |
| `/dwurdysharks config get landMine.power` | One setting, with its explanation |
| `/dwurdysharks config set landMine.breaksBlocks false` | Changes it and saves the file |
| `/dwurdysharks config reset landMine.breaksBlocks` | Back to the default |
| `/dwurdysharks config add spawning.blockedDimensions minecraft:the_nether` | Adds an entry to a list |
| `/dwurdysharks config remove spawning.blockedDimensions minecraft:the_nether` | Takes it out again |

Tab completes settings and values. The last part of a name is enough when only one setting ends that
way: `power` works, `enabled` doesn't. The answer says when a change applies. Most apply right away, also
to sharks that are already swimming around. It works from the console, command blocks and functions.

Operators (level 2, as for `/gamerule`) may use it. With a permissions mod such as LuckPerms, the node
`dwurdysharks.config` decides instead.

## Which knob wins (precedence)

| Concern | Mechanism | Override |
|---|---|---|
| Natural spawning on/off, per-species | config `spawning.*` | none (master) |
| Local (per-radius) caps | gamerules | live per world |
| Global (whole-dimension) caps | config `population.*` | gamerule `-1` = inherit config, `>=0` overrides |
| Damage/speed/health balance | config | per-species table stacks on global |
| Dryout timing, item eating, despawn | config | none |
| Spawn weights / group sizes | datapack biome-modifier JSON | datapack wins |
| Which sharks hunt players | gamerule `dwurdysharks:aggressive_sharks` | config `behavior.huntsPlayers.*` takes single species out |
| Items sharks drop or give | datapack loot tables, see below | datapack wins |

One `dwurdysharks:enforce_cap_for_manual_spawns` gamerule governs **both** local and global
caps for manual spawn paths (`/summon`, eggs, dispensers).

## Keys

Top level: `configVersion` (int, default `1`): schema marker managed by the
mod; a warning is logged if the file carries a newer version than the build.

### `[spawning]`

| Key | Default | Effect |
|---|---|---|
| `spawningEnabled` | `true` | `false` cancels **natural** spawns of every dwurdysharks species. Manual spawns (`/summon`, spawn egg, dispenser, bucket, breeding) still work, as an admin escape hatch. |
| `oceanOnly` | `true` | `true` restricts all water spawn predicates to the `dwurdysharks:shark_spawning_oceans` biome tag. `false` restores pre-1.4.0 behavior (any water body). |
| `spawning.species.<id>Enabled` | `true` | Per-species natural-spawn toggle for all 24 registered species (`axodile` … `whitetip_shark`; excludes projectiles). |
| `blockedDimensions` | `[]` | Dimensions where nothing of this mod spawns naturally, for example `["minecraft:overworld"]`. `"*"` means all. Manual spawns still work. |

### `[population]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `largeSharkGlobalCap` | `0` | 0–100000 | Maximum wild non-exempt `LARGE_SHARKS` entities **per dimension**; `0` = unlimited. Gamerule `dwurdysharks:large_shark_global_cap` overrides when set `>= 0`. |
| `ambientFishGlobalCap` | `0` | 0–100000 | Same for `AMBIENT_FISH` (krill, remora, pilot fish, roll particle). |

Exempt from both global and local caps: tamed, named, persistence-required,
bucket-released, and bred entities.

### `[damage]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `sharkDamageMultiplier` | `1.0` | 0–100 | Multiplier on every shark hit. |
| `megalodonDamage` | `20.0` | 0–1000 | Absolute base damage for Megalodon hits, before multipliers. |
| `seekerSharkDamage` | `10.0` | 0–1000 | Magic damage of the Thalassoger's homing seeker shark. Ignores armor, blocked by a raised shield. |
| `megalodonArmorBypass` | `false` | | `true` routes Megalodon hits through `dwurdysharks:megalodon_bite` (ignores armor). |
| `damage.speciesMultiplier.<id>` | `1.0` | 0–100 | Per-species damage multiplier, **stacks** with `sharkDamageMultiplier`. |
| `damage.speciesHealth.<id>` | `0.0` | 0–100000 | Absolute max-health override in half-hearts; `0` = inherit entity base. A shark keeps its share of health when the maximum changes. |

### `[movement]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `sharkSpeedMultiplier` | `1.0` | 0–100 | Global movement-speed multiplier for every mod entity. |
| `movement.speciesMultiplier.<id>` | `1.0` | 0–100 | Per-species speed multiplier, stacks with the global one. |

### `[behavior]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `dryoutDelayTicks` | `600` | 0–72000 | Ticks out of water before dryout starts (600 = 30 s). `0` disables dryout. |
| `dryoutDurationTicks` | `600` | 20–72000 | Duration of each dryout effect application. |
| `itemEatingEnabled` | `true` | | `false` stops all dropped-food-eater species from consuming dropped items. |
| `sharksAttackBoats` | `false` | | `true` makes `large_sharks`-tagged sharks path to and ram **occupied** boats (rowboats and chest boats) until they break, deterrent/border-marking use. Empty boats are ignored, tamed sharks are exempt, named/persistent sharks stay eligible. Independent of the `dwurdysharks:aggressive_sharks` gamerule. |
| `aggroFollowRangeMultiplier` | `1.0` | 0.1–10 | Scales `FOLLOW_RANGE`, how far sharks acquire and chase targets (see `dwurdysharks:aggressive_sharks` gamerule). |
| `mobsBreakBlocks` | `true` | | `false` stops axodiles from breaking ice and bonnethead sharks from trimming tall seagrass, without touching the `mobGriefing` gamerule. |
| `behavior.huntsPlayers.<id>` | `true` | | Whether this species hunts players while the gamerule `dwurdysharks:aggressive_sharks` is on. For the 14 species that can: `barracuda`, `blacktip_reef_shark`, `blue_shark`, `bonnethead_shark`, `bull_shark`, `cookiecutter_shark`, `greatwhiteshark`, `greenland_shark`, `lemon_shark`, `mako_shark`, `megalodon`, `nurse_shark`, `tiger_shark`, `whitetip_shark`. |

### `[despawn]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `hardDespawnDistanceBlocks` | `128` | 16–512 | Wild non-exempt mod entities are discarded when no player is within this distance (128 = vanilla WATER_CREATURE). Vanilla random soft-despawn (32–128) is unchanged, values below ~32 make it unreachable. |

### `[landMine]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | | `false`: land mines never go off. They can still be placed and picked up. |
| `breaksBlocks` | `true` | | `false`: the explosion hurts players and mobs but leaves every block standing. |
| `power` | `3.5` | 0–20 | Strength of the explosion. TNT is 4, a creeper is 3. |
| `fuseTicks` | `11` | 1–1200 | Ticks between the click and the explosion (20 = 1 second). |

To take the land mine out of a pack completely, also remove the recipe `dwurdysharks:land_mine_recipe`
with a datapack.

### `[bleeding]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | | `false`: nothing bleeds, whatever the source. |
| `playersBleed` | `true` | | `false`: only mobs bleed. |
| `damagePerHit` | `1.0` | 0–1000 | Damage of each hit in half-hearts. |
| `damageIntervalSeconds` | `3` | 1–60 | Seconds between two hits. |
| `scentRangeBlocks` | `12` | 0–64 | How far wild predators smell someone who bleeds. `0`: not at all. |
| `biteSeconds` | `10` | 0–3600 | Wound from a shark bite or a Serrated weapon. |
| `reflectedSeconds` | `5` | 0–3600 | Wound from hitting an axodile or a full set of Jagged armor up close. |
| `weaponSeconds` | `12` | 0–3600 | Wound from the shark tooth club or the spetum. |
| `jawsSeconds` | `20` | 0–3600 | Wound from someone with the Jaws effect. |

A wound of `0` seconds means that source causes no bleeding.

### `[parasite]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | | `false`: cookiecutter sharks bite like any other shark and never attach themselves. |
| `attachedSeconds` | `10` | 1–3600 | Seconds one stays attached before it lets go. |

### `[feeding]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | | `false`: sharks take no buckets from players and give no rewards. |
| `cooldownSeconds` | `300` | 0–86400 | Seconds until the same shark can be fed again. |
| `nurseSharkCooldownSeconds` | `30` | 0–86400 | The same for the nurse shark, which heals. |
| `bonusDurationPercent` | `100` | 0–1000 | Length of the effects a player gets. `0`: no effects. |

### `[taming]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | | `false`: nurse sharks and land sharks can't be tamed. Tame ones stay tame. |
| `chanceOneIn` | `3` | 1–1000 | One feeding in this many tames the animal. `1`: always. |

### `[weapons]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `homingRangeBlocks` | `15` | 0–64 | How far the Maelstrom Bow's arrow and the Thalassoger's seeker shark look for a target. `0`: they fly straight. |

### `[sharkPlushTrade]`

| Key | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | | `false`: expert shepherds don't offer the shark plushie. |
| `emeralds` | `29` | 1–64 | Its price. Both settings count for shepherds that learn the trade from now on. |

A datapack that replaces `dwurdysharks:shepherd/4/emerald_shark_plush` decides instead, unless it uses the
price `dwurdysharks:shark_plush_price`.

## Examples

A public server where nobody can blow up a build or lose blocks to a mob of this mod:

```
/dwurdysharks config set landMine.breaksBlocks false
/dwurdysharks config set behavior.mobsBreakBlocks false
```

Only Megalodons hunt players: `/gamerule dwurdysharks:aggressive_sharks true`, then set the other 13 species
of `behavior.huntsPlayers` to `false`.

Halve all shark speed, double only the bull shark:

```toml
[movement]
sharkSpeedMultiplier = 0.5
  [movement.speciesMultiplier]
  bull_shark = 4.0   # 0.5 x 4.0 = 2x net
```

Hard cap the server at 50 large sharks, still per-world overridable:

```toml
[population]
largeSharkGlobalCap = 50
# in-game per world: /gamerule dwurdysharks:large_shark_global_cap 30
```

## Species keys

`axodile`, `barracuda`, `basking_shark`, `blacktip_reef_shark`, `blue_shark`,
`bonnethead_shark`, `bull_shark`, `cookiecutter_shark`, `greater_axodile`,
`greatwhiteshark`, `greenland_shark`, `krill`, `land_shark`, `lemon_shark`,
`mako_shark`, `megalodon`, `nurse_shark`, `pilot_fish`, `remora`,
`roll_particle`, `thalassoger`, `tiger_shark`, `whale_shark`, `whitetip_shark`.

## Tags a pack can change

| Tag | Type | Effect |
|---|---|---|
| `dwurdysharks:shark_spawning_oceans` | biome | Biomes that count as ocean. Contains `#minecraft:is_ocean`, so modded oceans in that tag get sharks too, chosen by `c:is_cold/overworld`, `c:is_hot/overworld` or neither. |
| `dwurdysharks:causes_bleeding` | entity type | Attackers whose hit applies Bleeding. |
| `dwurdysharks:smells_blood` | entity type | Wild mobs that turn on whoever is bleeding within `bleeding.scentRangeBlocks`. |
| `dwurdysharks:drops_zombie_head` | entity type | Victims that leave a zombie head when an oceanic whitetip shark kills them. |

## Loot tables a pack can change

| Loot table | When it is used | Default |
|---|---|---|
| `dwurdysharks:gameplay/feeding/<species>` | A player feeds that shark a bucket | Blue shark: turtle scute. Greenland shark: Tide armor trim. Lemon shark: sucker. Tiger shark: shark tooth. |
| `dwurdysharks:gameplay/kills/<species>` | The shark kills something, on top of the victim's own drops. For `mako_shark`, `megalodon` and `whitetip_shark` | Mako: bone meal. Megalodon: a tooth for a greater axodile. Whitetip: mob heads, scutes, emeralds. |
| `dwurdysharks:entities/<species>` | The animal dies | `krill`, `barracuda`, `pilot_fish`, `remora`, `axodile`, `greater_axodile` and `thalassoger` have one. Sharks drop nothing; a pack can add a table for any of them. |

`<species>` for feeding is one of `basking_shark`, `blue_shark`, `bull_shark`, `greatwhiteshark`,
`greenland_shark`, `lemon_shark`, `mako_shark`, `megalodon`, `nurse_shark`, `tiger_shark` and
`whale_shark`. A species without a table gives no item, so adding the file is enough. To change one, put
your own file at `data/dwurdysharks/loot_table/...` in a datapack.

The mutated egg and shark fins in pillager outposts and woodland mansions are added by the
global loot modifiers `dwurdysharks:pillager_outpost` and `dwurdysharks:woodland_mansion`,
which read the loot table `dwurdysharks:chests/illager_shark_goods`.
