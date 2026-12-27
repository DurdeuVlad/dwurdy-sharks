# A world made with Ben's Sharks

`tools/ci-legacy-migration.sh` opens this world and checks that nothing of it got lost.

| World | Made with |
|---|---|
| `bens-sharks-1.20.1.zip` | Forge 47.4.32, GeckoLib 4.8.6, Ben's Sharks 1.3.0 |

To make it again: start a server of that version with `level-type=flat` and
`generate-structures=false`, run the commands of the `.commands` file in the
console, stop the server, and pack `level.dat`, `data`, `serverconfig`,
`region/r.0.0.mca` and `entities/r.0.0.mca` under a folder named `world`.
