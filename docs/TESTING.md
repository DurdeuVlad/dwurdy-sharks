# Testing Dwurdy Sharks

## Build gate

The current maintained target is Minecraft 26.1.2 on NeoForge 26.1.2.71 or newer with
Java 25. Run:

```powershell
.\gradlew.bat clean build
```

Run the static regression guards as well:

```powershell
pwsh -NoProfile -File tools/verify-persistence.ps1
pwsh -NoProfile -File tools/verify-ocean-spawns.ps1
pwsh -NoProfile -File tools/verify-spawn-caps.ps1
pwsh -NoProfile -File tools/verify-performance.ps1
pwsh -NoProfile -File tools/verify-config.ps1
```

The build must finish successfully and produce a jar in `build/libs/`. A
passing Gradle build is a compilation and packaging check, not a claim of
complete in-game coverage.

## GameTest suite

`src/main/java/com/dwurdy/sharks/gametest/DwurdySharksGameTests.java`
registers the full regression + stress suite. Run it with:

```powershell
.\gradlew.bat runGameTestServer
```

Each test runs in its own GameTest batch, so scenarios do not execute
concurrently in the same world. The run passes when the log reports
`All 100 required tests passed` with no `(optional) ... failed` warnings.

CI runs the suite on every pull request and before every release, with
`JAVA_TOOL_OPTIONS="-Dsharks.stress.seconds=15 -Dsharks.tickBudgetScale=3"`:
15-second stress profiles and tick budgets scaled 3x for 2-vCPU shared runners.
That is a regression smoke, not release-budget evidence; the knobs table below
lists every property.

### The behaviour record

`src/main/resources/gametest/behaviour.txt` holds what the mod does, as plain text: every id, item, block,
effect and brewing recipe, and for every animal its numbers, AI goals, saved and synced data, sounds, and what happens
when it is hurt, fed, touched, left on land or put next to something. The test `behavesLikeTheRecord` writes the same
text for the code at hand and fails on the first line that differs. Names of the mod's own classes never appear in it,
so code can be renamed and moved freely.

When a change of the game is wanted, copy `run/behaviour-now.txt` over the record. The difference in
the pull request then shows exactly what players will notice.

Required tests:

| Batch | Covers |
|---|---|
| `behaviour` | the whole mod against the behaviour record |
| `aggressive_off` / `aggressive_on` / `aggressive_whaleshark` / `aggressive_tamed` | `dwurdysharks:aggressive_sharks` gamerule gating; filter feeders never target; tamed sharks never target owner |
| `tamed_follow` | tamed sharks do not path to an owner standing on land |
| `spawn_biomes` | `SpawnPlacements.checkSpawnRules` rejects river/swamp/plains, accepts ocean biomes; every biome carrying mod spawn data is in `dwurdysharks:shark_spawning_oceans`, or in `dwurdysharks:shallows` for sea lions and leopard sharks |
| `bens_features` | what came from Ben's Sharks 1.3.0: hiding, digging, dashing, leaping, rolling, minions, Seeking, Vortex, Mega Mouth, spawn chance and time, stats |
| `dryout_once` | dryout effect applies exactly once after the 600-tick delay and counts down; `workQueue` stays flat while beached |
| `cap` | natural spawns plateau at exactly `dwurdysharks:large_shark_local_cap=8` out of 40 attempts; cancelled spawns never join the world |
| `cap_exemptions` | tamed, named, and persistence-required sharks bypass the cap; a 9th wild shark is rejected |
| `cap_abuse` | 2,000-attempt spawn storm plateaus at 8, post-storm P95 < 50 ms, no workQueue growth |
| `cap_disabled` | `dwurdysharks:large_shark_local_cap=0` disables enforcement, 150/150 spawn, heap is reclaimed after despawn+GC |
| `customization` | every setting can be set and reset by `/dwurdysharks config`, defaults match older versions, each 1.6.0 switch works, loot tables give what was fixed in code before |
| `bens_sharks` | worlds of Ben's Sharks: every old id finds its successor, old gear, mobs, blocks, game rule and advancements come over |
| `despawn` | wild shark despawns past 128 blocks; tamed shark persists |

Optional (timed) stress profiles — each runs at least
`-Dsharks.stress.seconds` wall-clock seconds (default 300):

| Batch | Profile |
|---|---|
| `stress_baseline` | empty-world reference; asserts zero mod entities after purge and P95 < 50 ms |
| `stress_population_100` | 100 mixed sharks (prey species included) with per-sample top-up, survival player present, `dwurdysharks:aggressive_sharks=true` |
| `stress_population_500` | same at target 500; asserts the sustained trough stays >= target/4 |
| `stress_dryout_beached` | 60 beached sharks per 1,200 ticks; asserts queue growth stays linear in live beached count (`start + 128 + 8 per beached shark`) |
| `stress_item_eat` | 70 filter feeders + 30 item drops per 600 ticks, top-up maintained |

Every stress sample logs spawned/alive counts, `avg tick`, and `p95 tick`
(computed from `MinecraftServer.getTickTimesNanos()`). The release budget is
**P95 tick time < 50 ms** on the target host.

### Knobs

| System property | Default | Purpose |
|---|---|---|
| `sharks.stress.seconds` | `300` | wall-clock seconds per timed profile; **never set below 300 for gate evidence** |
| `sharks.stress.abuseAttempts` | `2000` | spawn attempts in `cap_abuse` |
| `sharks.stress.capDisabledCount` | `150` | population in `cap_disabled` |
| `sharks.stress.population` | `100` | target for `stress_population_100` |
| `sharks.stress.population.500` | `500` | target for `stress_population_500` |

Pass them to the forked JVM via `JAVA_TOOL_OPTIONS`, e.g.
`$env:JAVA_TOOL_OPTIONS="-Dsharks.stress.seconds=15"` for a fast smoke pass
(not valid as gate evidence).

### Manual profiling (Spark)

The automated suite measures tick times through the server API rather than an
external profiler. This is a **documented deviation** from the original
request to profile with Spark: Spark is not a test-runtime dependency, so the
GameTest server cannot load it. To collect Spark evidence on a real server:

1. Build the jar (`.\gradlew.bat build`) and install it plus GeckoLib 5.5.x and
   [spark](https://spark.lucko.me/) on a dedicated test server.
2. Run `/spark tps` and `/spark profiler start --timeout 300` under each load
   profile above, then compare spark's MSPT/P95 with the GameTest numbers.

The vanilla GameTest server also writes a Java Flight Recorder capture under
`runs/gameTestServer/` for offline analysis.

For a dedicated-server smoke boot, run `./gradlew runServer --no-daemon` (or
`.\gradlew.bat runServer --no-daemon` on Windows), confirm the log reaches
`Done`, then stop the test server. This confirms that NeoForge can discover the
mod and its required GeckoLib dependency on the target version.

## Real server checks

These two run on every change in `ci.yml`, with the oldest and the newest supported NeoForge and
GeckoLib. They need bash, Python 3, `unzip` and Java 25.

```bash
./gradlew build
tools/ci-production-boot.sh 26.1.2.130 5.5.3 /tmp/sharks-server
tools/ci-world-upgrade.sh /tmp/sharks-server
```

The first starts a real NeoForge server with the release jar, summons all 23 creatures and fails on
any error in the log. The second opens a world saved on 1.21.1, one saved on 1.20.1, and one of each made
with Ben's Sharks (`tools/fixtures`), and checks that items, stored items, names, owners, gear and game rules are
still there.

## Persistent-shark regression check

Run a dedicated test world with the built jar and GeckoLib 5.5.x installed.

1. Spawn a wild large shark with its spawn egg in a safe ocean test area.
2. Travel far enough away for the normal mob-despawn distance and wait for
   the normal despawn window. The wild shark should be eligible for despawn.
3. Tame another tamable shark using its normal food interaction, leave the
   area, return after the same interval, and confirm the tamed shark remains.
4. Repeat the first check after a failed taming attempt. A failed attempt must
   not turn a wild shark into a permanently persistent entity.

The regression is fixed in the entity persistence paths. As of 1.3.0 the mod
id is `dwurdysharks` (previously `benssharks`). Since 1.7.0 worlds saved with
`benssharks:*` ids open on every supported Minecraft version (`compat/LegacyBensSharksIds.java`);
still test upgrades on a backup copy.

## Release evidence

Record the Minecraft version, NeoForge version, Java version, GeckoLib version,
build command, artifact name, and the result of the wild/tamed checks in the
release notes or pull request. Do not publish an unexecuted behavior check as
passing.
