# Test worlds from older Minecraft versions

`tools/ci-world-upgrade.sh` starts a Minecraft 26.1.2 server on each of these
worlds and checks that nothing of the mod got lost.

| World | Made with |
|---|---|
| `world-1.21.1.zip` | NeoForge 21.1.268, GeckoLib 4.9.6, Dwurdy Sharks 1.5.0 |
| `world-1.20.1.zip` | Forge 47.4.32, GeckoLib 4.8.6, Dwurdy Sharks 1.5.0 |
| `bens-sharks-1.21.1.zip` | NeoForge 21.1.248, GeckoLib 4.9.6, Ben's Sharks 1.2.6 |
| `bens-sharks-1.20.1.zip` | Forge 47.4.32, GeckoLib 4.8.6, Ben's Sharks 1.3.0 |

To make one again: start a server of that version with `level-type=flat` and
`generate-structures=false`, run the commands of the `.commands` file in the
console, stop the server, and pack `level.dat`, `data`, `serverconfig`,
`region/r.0.0.mca` and `entities/r.0.0.mca` under a folder named `world`.
