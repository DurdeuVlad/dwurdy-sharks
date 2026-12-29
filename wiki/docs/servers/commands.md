---
title: Change settings in the game
description: "One command for all 287 settings. No restart."
keywords: [disable axodile, spawn rate, turn off, remove, command, config, permission, luckperms, operator, toml, dwurdysharks config]
---
| Command | What it does |
|---|---|
| `/dwurdysharks config` | Shows all groups, and every setting that you changed |
| `/dwurdysharks config list landMine` | Shows the settings of one group |
| `/dwurdysharks config get landMine.power` | Explains one setting |
| `/dwurdysharks config set landMine.power 2` | Changes it and saves it |
| `/dwurdysharks config reset landMine.power` | Puts it back to normal |
| `/dwurdysharks config add spawning.blockedDimensions minecraft:the_nether` | Adds something to a list |
| `/dwurdysharks config remove spawning.blockedDimensions minecraft:the_nether` | Takes it out again |

Press Tab to complete settings and values. The answer tells you when a change counts. Most count at once, also for sharks that already swim around. The command works in the chat, in the console and in command blocks.

[All settings](settings.md) explains what each one does.

## Who may use it

Operators of level 2 or higher. With a permissions mod such as LuckPerms, the node `dwurdysharks.config` decides.

## Ready to copy

**A public server where nobody can blow up a build:**

```
/dwurdysharks config set landMine.breaksBlocks false
/dwurdysharks config set behavior.mobsBreakBlocks false
```

**No axodiles**, the ones that always hunt players:

```
/dwurdysharks config set spawning.species.axodileEnabled false
/dwurdysharks config set spawning.species.greater_axodileEnabled false
/dwurdysharks config set behavior.thalassogersInRaids false
```

**Half as many krill, megalodons only at night:**

```
/dwurdysharks config set spawning.chancePercent.krill 50
/dwurdysharks config set spawning.time.megalodon night
```

**A megalodon as a boss** with 600 health:

```
/dwurdysharks config set damage.speciesHealth.megalodon 600
```

**Sharks that break boats**, to keep players near the shore:

```
/dwurdysharks config set behavior.sharksAttackBoats true
```

## In the file

| Minecraft | File |
|---|---|
| **26.1.2 and 1.21.1** | `config/dwurdysharks-server.toml`. A copy in `serverconfig` inside the world folder wins for that world. |
| **1.20.1** | `serverconfig/dwurdysharks-server.toml` inside the world folder |

The game writes it at the first start, and a change counts as soon as you save the file.

In singleplayer on 26.1.2 and 1.21.1 you can also open **Mods, Dwurdy Sharks, Config** while you are in the world.
