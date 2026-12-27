# Game rules

All rules live in the `mobs` category and are named `dwurdysharks:<rule>`, the
form Minecraft uses since 1.21.11. Set per world with
`/gamerule dwurdysharks:<rule> <value>`; changes take effect immediately.

## `dwurdysharks:aggressive_sharks`

- Type: boolean. Default: `false`.

When `false` (the default), sharks behave exactly as in previous versions:
they hunt their normal aquatic prey and retaliate when hurt, but never seek
out players.

When `true`, the large predatory species additionally hunt players as prey:

- Great white shark (`dwurdysharks:greatwhiteshark`)
- Bull shark
- Tiger shark
- Mako shark
- Bonnethead shark
- Blacktip reef shark
- Lemon shark
- Cookiecutter shark
- Megalodon
- Blue shark
- Greenland shark
- Oceanic whitetip shark
- Nurse shark (tamed individuals never target their owner)
- Barracuda
- Goblin shark
- Leopard shark (tamed individuals never target their owner)
- Sawshark
- Thresher shark

Filter feeders and non-predatory species are intentionally unaffected and
stay passive even with the rule enabled: whale shark, basking shark, megamouth
shark, angelshark, sea lion, sardine, shark minion, krill,
remora, pilot fish, axodile, greater axodile, land shark, and thalassoger.

The rule is strictly opt-in; existing worlds and servers upgrading in place
keep the previous passive behavior because the default is `false`. How far
sharks notice targets is tuned via `behavior.aggroFollowRangeMultiplier` in
`dwurdysharks-server.toml`.

## `dwurdysharks:large_shark_local_cap`

- Type: int. Default: `24`.

Maximum wild, non-exempt `LARGE_SHARKS`-tagged entities within
`dwurdysharks:spawn_cap_radius` blocks of a spawn point. Additional wild spawns
in that radius are refused. `0` disables the local cap (global caps still
apply).

## `dwurdysharks:ambient_fish_local_cap`

- Type: int. Default: `64`.

Same as `dwurdysharks:large_shark_local_cap` but for `AMBIENT_FISH`-tagged
entities (krill, remora, pilot fish, sardines and their shoals).

## `dwurdysharks:spawn_cap_radius`

- Type: int. Default: `128`.

Radius in blocks within which the local caps count existing entities.

## `dwurdysharks:enforce_cap_for_manual_spawns`

- Type: boolean. Default: `true`.

When `true`, `/summon`, spawn eggs, and dispensers are refused once a cap
(local **or** global) is reached. When `false`, manual spawn paths ignore
caps entirely — natural spawns are still capped. Bucket-released and bred
entities are always exempt.

## `dwurdysharks:large_shark_global_cap`

- Type: int. Default: `-1` (inherit config).

Whole-dimension ceiling on wild non-exempt `LARGE_SHARKS` entities —
independent of spawn location, unlike the local caps. `-1` inherits
`population.largeSharkGlobalCap` from `dwurdysharks-server.toml`;
`>= 0` overrides it for this world; effective `0` = unlimited.

## `dwurdysharks:ambient_fish_global_cap`

- Type: int. Default: `-1` (inherit config).

Same as `dwurdysharks:large_shark_global_cap` for `AMBIENT_FISH`; inherits
`population.ambientFishGlobalCap`.

## Cap semantics (local and global)

Counted at spawn-finalize only — there is no per-tick population scan.
Exempt from counts and never refused: tamed, named (`NameTag`),
persistence-required, bucket-released, and bred entities. When both caps are
active a spawn must pass the local check first, then the global check.

## Worlds from Minecraft 1.20.1 and 1.21.1

Before 1.21.11 the rules had names in one word. The first start of an older
world copies each saved value to the new name and writes one log line per rule
(`Kept game rule ... from the older world as ...`). Command blocks and scripts
that set the old names have to be changed by hand.

| Name on 1.20.1 and 1.21.1 | Name on 26.1.2 |
|---|---|
| `dwurdySharksAggressiveSharks` | `dwurdysharks:aggressive_sharks` |
| `dwurdySharksLargeSharkLocalCap` | `dwurdysharks:large_shark_local_cap` |
| `dwurdySharksAmbientFishLocalCap` | `dwurdysharks:ambient_fish_local_cap` |
| `dwurdySharksSpawnCapRadius` | `dwurdysharks:spawn_cap_radius` |
| `dwurdySharksEnforceCapForManualSpawns` | `dwurdysharks:enforce_cap_for_manual_spawns` |
| `dwurdySharksLargeSharkGlobalCap` | `dwurdysharks:large_shark_global_cap` |
| `dwurdySharksAmbientFishGlobalCap` | `dwurdysharks:ambient_fish_global_cap` |
