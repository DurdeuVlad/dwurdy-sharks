---
title: Questions and problems
description: "Short answers to what players and server owners ask."
keywords: [help, problem, crash, no sharks, despawn, bug, singleplayer, bens sharks]
---
## Playing

### I see no sharks

- Look in an **ocean**. In rivers and lakes there are none, unless the owner of the server changed that.
- Some are rare. In warm water you meet something within minutes. A megalodon takes patience, and goblin and megamouth sharks only appear at night.
- In peaceful water you may have reached the limit: no more than 24 big animals live within 128 blocks. Sail on.
- Check the server: `/gamerule doMobSpawning` must be `true`, and `/dwurdysharks config get spawning.spawningEnabled` too.

### My shark is gone

Wild sharks disappear when nobody is near, as other wild animals of the sea do. A **tame** or **named** one stays, and so does one from a bucket.

### Why does a shark attack me although I did nothing?

You bleed, you bumped into it, you wear metal armor near a barracuda, or it is an axodile. Or the server turned the game rule on. [All reasons](start/danger.md)

### My shark flops around

It is out of the water. After 30 seconds it takes damage. Rain helps, water is better.

### How do I get a Megalodon Tooth?

Not by killing a megalodon. A megalodon must kill a [greater axodile](animals/greater_axodile.md). Both live in deep cold oceans, so lead one to the other.

### Are there special names?

Yes. Name a great white **Deep Blue** or a tiger shark **Kamakai** with a name tag.

## Server and versions

### Does every player need the mod?

Yes. Server and players need the same version, and GeckoLib. [Which file do I need?](servers/install.md)

### Do sharks slow my server down?

This mod exists because of that. In older versions of Ben's Sharks, wild sharks never disappeared and piled up until the server ran out of memory. Here they go when nobody is near, and there is a limit per area. In our test, 184 animals took about 3 of the 50 milliseconds that a server has for each tick.

### How do I stop sharks from spawning?

`/dwurdysharks config set spawning.spawningEnabled false`. For one kind only: `/dwurdysharks config set spawning.species.axodileEnabled false`.

### Can I use it together with Ben's Sharks?

No, never load both at the same time. [How to change over](servers/bens.md)

### May I put it into my modpack?

Yes. It is free under the LGPL-3.0 license, and you do not need to ask.

### I found a bug

[Tell us on GitHub](https://github.com/DurdeuVlad/dwurdy-sharks/issues), with your Minecraft version, the version of the mod and the log file.
