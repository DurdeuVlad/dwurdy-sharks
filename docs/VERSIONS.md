# Version support and branch policy

## Current verified targets

| Branch | Minecraft | Loader | GeckoLib | Java | Jar |
|---|---|---|---|---|---|
| `master` | 1.21.1 | NeoForge 21.1.x | 4.x | 21 | `dwurdysharks-<version>.jar` |
| `1.20.1` | 1.20.1 | Forge 47.1+ (verified on 47.1.0 and 47.4.32) | 4.4+ (verified on 4.4.9 and 4.8.6) | 17 | `dwurdysharks-<version>+mc1.20.1-forge.jar` |

Mod ID on both: `dwurdysharks` (renamed from `benssharks` in 1.3.0). The 1.20.1 build also
loads worlds saved with `benssharks` ids by remapping them on load
(`compat/LegacyBensSharksIds.java`, checked in CI by `tools/ci-legacy-migration.sh`).

No Fabric build and no other Minecraft version is claimed.

### How the 1.20.1 branch is verified

- `./gradlew runGameTestServer`: the same 48 required GameTests as 1.21.1, on the dev server.
- `tools/ci-production-boot.sh`: the release jar on the official Forge 1.20.1 dedicated server
  (oldest and newest supported Forge and GeckoLib), every mod mob summoned and ticked over RCON,
  zero error lines allowed.
- `tools/ci-legacy-migration.sh`: a world made with Ben's Sharks 1.3.0 loads with its mobs,
  blocks, items and game rule intact.
- All `tools/verify-*.ps1` static guards.

The 1.20.1 build uses ModDevGradle's `legacyforge` plugin against NeoForged's 1.20.1 Forge
fork (`forge_version` in gradle.properties); the jar it produces is a normal Forge jar (SRG
names) and runs on official Forge 47.x, which CI proves on every change.

## Support boundary

Future version listings and launcher artifacts must target **Minecraft 1.12.x or newer**. Versions below 1.12 are out of scope. A version may be advertised only after its branch has been built and tested; the policy is not a promise that every 1.12+ version is already available.

## Branch policy

The repository follows the versioned-branch shape used by the DwurdyVlad reference repositories:

- `master` is the integration/default branch.
- Each supported Minecraft target gets a version branch named with the Minecraft version, for example `1.21.1`.
- Version-specific fixes should land on the relevant version branch and be carried to `master` when they apply generally.
- A future target should not be represented by a branch, release, or launcher listing until it has a reproducible build and a matching verification pass.

The existing `master` (1.21.1) and `1.20.1` branches describe the current repository layout; they are not evidence of support for unbuilt versions.

## Publishing checklist for a future target

Before listing another 1.12.x-or-newer target on a mod launcher:

1. Create or update the matching version branch.
2. Build the jar from that branch with the correct loader and dependencies.
3. Test installation and the relevant gameplay behavior on that Minecraft version.
4. Confirm that the mod ID and migration behavior are documented accurately.
5. Publish only the tested loader/version combination, with no implied support for neighboring versions.

## CurseForge publishing

`.github/workflows/release.yml` publishes to CurseForge when a `v*` tag is
pushed (or via manual dispatch). The workflow file of the tagged commit is the
one that runs, so each branch carries its own copy:

- 1.21.1 (`master`): tag `v<mod_version>`, changelog
  `docs/releases/v<mod_version>-mc1.21.1.md`.
- 1.20.1 (`1.20.1`): tag `v<mod_version>-mc1.20.1`, changelog
  `docs/releases/v<mod_version>-mc1.20.1.md`; uploads the
  `+mc1.20.1-forge` jar as Forge / 1.20.1 / Java 17 after the GameTests and a
  production-server boot pass.

Both need two repository settings:

- **Variable** `CURSEFORGE_PROJECT_ID`: the Dwurdy Sharks CurseForge project
  ID (1693295). Do not reuse the upstream Ben's Sharks project (`987388`).
- **Secret** `CURSEFORGE_TOKEN`: a CurseForge API token with file-upload
  permission for that project.

The workflow fails fast if either is unset, so a tag push cannot produce a
misconfigured or misattributed release.
