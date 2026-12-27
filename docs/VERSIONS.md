# Version support and branch policy

## Verified targets

| Branch | Minecraft | Loader | GeckoLib | Java |
|---|---|---|---|---|
| `ver/26.1.2` (this one) | 26.1.2 | NeoForge 26.1.2.71 or newer | 5.5.1 or newer | 25 |
| `master` | 1.21.1 | NeoForge 21.1.x | 4.x | 21 |
| `1.20.1` | 1.20.1 | Forge 47.x | 4.x | 17 |

The mod ID is `dwurdysharks` on all of them. It was `benssharks` before 1.3.0. Since 1.7.0
worlds with the old ids, those of Ben's Sharks included, open on every branch.
No other Minecraft version or loader has been built or tested.

## Support boundary

Future version listings and launcher artifacts must target **Minecraft 1.12.x or newer**. Versions below 1.12 are out of scope. A version may be advertised only after its branch has been built and tested; the policy is not a promise that every 1.12+ version is already available.

## Branch policy

- `master` is the default branch and holds the 1.21.1 version.
- Every other Minecraft version has its own branch: `ver/26.1.2`, and `1.20.1` from before this rule.
- The version number of the mod means the same on every branch.
- A bug fix goes to `master` first, then to every other branch that has the bug.
- A new target gets a branch only with a build and a test run that pass.

## Publishing checklist for a future target

Before listing another 1.12.x-or-newer target on a mod launcher:

1. Create or update the matching version branch.
2. Build the jar from that branch with the correct loader and dependencies.
3. Test installation and the relevant gameplay behavior on that Minecraft version.
4. Confirm that the mod ID and migration behavior are documented accurately.
5. Publish only the tested loader/version combination, with no implied support for neighboring versions.

## CurseForge publishing

`.github/workflows/release.yml` publishes to CurseForge when a `v*` tag is
pushed (or via manual dispatch). It requires two repository settings:

- **Variable** `CURSEFORGE_PROJECT_ID`: the Dwurdy Sharks CurseForge project
  ID. Do not reuse the upstream Ben's Sharks project (`987388`).
- **Secret** `CURSEFORGE_TOKEN`: a CurseForge API token with file-upload
  permission for that project.

The workflow fails fast if either is unset, so a tag push cannot produce a
misconfigured or misattributed release. The changelog is taken from
`docs/releases/v<mod_version>-mc26.1.2.md`.

On this branch the tag is `v<mod_version>-mc26.1.2`, for example `v1.5.2-mc26.1.2`.
